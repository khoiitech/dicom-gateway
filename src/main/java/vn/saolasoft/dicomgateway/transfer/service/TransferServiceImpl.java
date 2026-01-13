package vn.saolasoft.dicomgateway.transfer.service;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import vn.saolasoft.core.application.exception.AppException;
import vn.saolasoft.core.application.exception.ObjectNotFoundException;
import vn.saolasoft.dicomgateway.event.dto.Event;
import vn.saolasoft.dicomgateway.module.transaction.dto.TransactionDTO;
import vn.saolasoft.dicomgateway.module.transaction.service.TransactionService;
import vn.saolasoft.dicomgateway.transfer.dto.ChunkDTO;
import vn.saolasoft.dicomgateway.transfer.dto.InstanceDTO;
import vn.saolasoft.dicomgateway.transfer.dto.PushCreateDTO;
import vn.saolasoft.dicomgateway.transfer.dto.TransferResponseDTO;
import vn.saolasoft.dicomgateway.util.Caller;
import vn.saolasoft.dicomgateway.util.ObjectMapperUtil;
import vn.saolasoft.dicomgateway.util.TransactionStatus;
import vn.saolasoft.dicomgateway.util.URIUtil;

import java.io.*;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.channels.OverlappingFileLockException;
import java.nio.file.Files;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.zip.GZIPInputStream;

@Service("transferService")
public class TransferServiceImpl implements TransferService {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final String uploadPath;

    private final TransactionService transactionService;

    private final ApplicationEventPublisher publisher;

    public TransferServiceImpl(@Value("${dicom.temp.baseDir}") String uploadPath,
                               TransactionService transactionService,
                               ApplicationEventPublisher publisher) {
        this.uploadPath = URIUtil.ensureTrailingSlash(uploadPath);
        this.transactionService = transactionService;
        this.publisher = publisher;
    }

    private void saveTransaction(String transactionId, PushCreateDTO object) {
        TransactionDTO transactionDTO = new TransactionDTO();
        transactionDTO.setId(transactionId);
        transactionDTO.setPayload(ObjectMapperUtil.getInstance().toJson(object));

        transactionService.create(transactionDTO, Caller.system());
        logger.debug("Saved transaction {}", transactionDTO);
    }

    @Override
    public TransferResponseDTO initPush(PushCreateDTO object) {
        String transactionId = UUID.randomUUID().toString();
        logger.info("[{}] Init push: {}", transactionId, object);

        // Save object to database and transactionId and cache
        saveTransaction(transactionId, object);

        for (InstanceDTO instance : object.getInstances()) {
            try {
                // Create the file path
                String filePath = uploadPath + transactionId + File.separator + instance.getId() + ".dcm";
                File file = new File(filePath);

                // Create parent directories if needed
                File parentDir = file.getParentFile();
                Files.createDirectories(parentDir.toPath());

                // Pre-allocate the file with the correct size
                try (RandomAccessFile raf = new RandomAccessFile(file, "rw")) {
                    raf.setLength(instance.getSize());
                }
                logger.info("Pre-allocated file {} with size {}", filePath, instance.getSize());
            } catch (IOException e) {
                logger.error("Failed to pre-allocate file for instance {}: {}",
                        instance.getId(), e.getMessage());
                throw new AppException("Failed to pre-allocate file for instance " + instance.getId(), e);
            }
        }
        return new TransferResponseDTO(transactionId, "/transfers/push/" + transactionId);
    }

    @Override
    public String commitPush(String transactionId) {
        // Publish event to notify storescu, send message to RIS or any other system
        TransactionDTO transaction = transactionService.get(transactionId);
        if (transaction == null) {
            logger.error("{} Transaction not found", transactionId);
            throw new ObjectNotFoundException("Transaction not found");
        }
        Event event = new Event(this, transactionId, true);
        publisher.publishEvent(event);
        return "{}";
    }

    @Override
    public String discardPush(String transactionId) {
        return "{}";
    }

    @Override
    public String savePush(String transactionId, Integer bucketId, HttpServletRequest request) {
        try {
            logger.info("[{}] BucketID {} saving chunks", transactionId, bucketId);
            InputStream inputStream = request.getInputStream();

            TransactionDTO transactionDTO = transactionService.get(transactionId);
            if (transactionDTO == null) {
                logger.error("{} Transaction not found", transactionId);
                throw new ObjectNotFoundException("Transaction not found");
            }
            PushCreateDTO pushCreateDTO = ObjectMapperUtil.getInstance().fromJson(transactionDTO.getPayload(), PushCreateDTO.class);
            if (pushCreateDTO == null) {
                logger.error("{} Can not parse transaction payload", transactionId);
                throw new AppException("Can not parse transaction payload");
            }

            List<ChunkDTO> chunks = pushCreateDTO.getBuckets().get(bucketId);
            byte[] allBytes = "none".equals(pushCreateDTO.getCompression()) ? readAllBytes(inputStream) : readGzipBytes(inputStream);
            int pos = 0;
            for (ChunkDTO chunk : chunks) {
                // Extract the chunk data from the input stream data at the current position
                byte[] chunkData = new byte[chunk.getSize()];
                System.arraycopy(allBytes, pos, chunkData, 0, chunk.getSize());
                Optional<InstanceDTO> any = pushCreateDTO.getInstances().stream().filter(i -> i.getId().equals(chunk.getId())).findAny();

                // Write to file
                File file = new File(uploadPath + transactionId + File.separator + chunk.getId() + ".dcm");
                File parentDir = file.getParentFile();
                Files.createDirectories(parentDir.toPath());

                // Use file channel for locking
                try (RandomAccessFile outFile = new RandomAccessFile(file, "rw"); FileChannel channel = outFile.getChannel()) {
                    // Try to acquire a lock on just the region we're writing
                    FileLock lock = null;
                    try {
                        // Try to acquire the lock with timeout
                        long startTime = System.currentTimeMillis();
                        while (lock == null && System.currentTimeMillis() - startTime < 5000) {
                            try {
                                lock = channel.tryLock(chunk.getOffset(), chunk.getSize(), false);
                                if (lock == null) {
                                    // Lock couldn't be acquired, wait a bit
                                    Thread.sleep(100);
                                }
                            } catch (OverlappingFileLockException e) {
                                // Another process has this region locked
                                Thread.sleep(100);
                            }
                        }

                        if (lock == null) {
                            throw new IOException("Could not acquire lock after 5 seconds");
                        }

                        // Write the data
                        ByteBuffer buffer = ByteBuffer.wrap(chunkData);
                        channel.position(chunk.getOffset());
                        channel.write(buffer);
                    } finally {
                        // Always release the lock
                        if (lock != null) {
                            lock.release();
                        }
                    }
                }

                // Move to the next chunk position in the input data
                pos += chunk.getSize();
                logger.trace("pos={}", pos);
            }
            return "success";
        } catch (Exception e) {
            logger.error("Failed to save chunk: {}", e.getMessage());
            return e.getMessage();
        }
    }

    private static byte[] readAllBytes(InputStream inputStream) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        int bytesRead;
        byte[] data = new byte[8192];

        while ((bytesRead = inputStream.read(data, 0, data.length)) != -1) {
            buffer.write(data, 0, bytesRead);
        }

        return buffer.toByteArray();
    }

    private static byte[] readGzipBytes(InputStream originalStream) throws IOException {
        // Using try-with-resources to automatically close all streams
        try (
                // Create appropriate wrapper based on the encoding
                InputStream inputStream = new GZIPInputStream(originalStream);

                // Create output stream for reading the data
                ByteArrayOutputStream baos = new ByteArrayOutputStream()
        ) {
            // Read from the decompressed stream
            byte[] buffer = new byte[1024];
            int len;
            while ((len = inputStream.read(buffer)) > 0) {
                baos.write(buffer, 0, len);
            }

            // Get the uncompressed data as a byte array
            return baos.toByteArray();
        }
    }

}
