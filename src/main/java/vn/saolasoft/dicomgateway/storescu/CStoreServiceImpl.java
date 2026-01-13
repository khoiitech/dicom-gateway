package vn.saolasoft.dicomgateway.storescu;

import org.dcm4che3.net.Status;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.weasis.dicom.op.CStore;
import org.weasis.dicom.param.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

@Service("cStoreService")
public class CStoreServiceImpl implements CStoreService {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Value("${storescu.sourceAETitle:GATEWAY}")
    private String sourceAETitle;

    @Value("${storescu.connectTimeout:3000}")
    private int connectTimeout;

    @Value("${storescu.acceptTimeout:5000}")
    private int acceptTimeout;

    @Override
    public boolean store(String path, DicomNode target) {
        AdvancedParams params = new AdvancedParams();
        ConnectOptions connectOptions = new ConnectOptions();
        connectOptions.setConnectTimeout(connectTimeout);
        connectOptions.setAcceptTimeout(acceptTimeout);
        params.setConnectOptions(connectOptions);
        DicomProgress progress = new DicomProgress();
        progress.addProgressListener(
                progress1 -> {
                    logger.debug("DICOM Status: {}", progress1.getStatus());
                    if (progress1.isLastFailed()) {
                        logger.error("Last file has failed: {}", progress1.getProcessedFile());
                    }
                });

        DicomNode calling = new DicomNode(sourceAETitle);
        List<String> files = getFiles(path);
        logger.debug("C-STORE from {} >> {} with {} files", sourceAETitle, target, files.size());

        DicomState state = CStore.process(params, calling, target, files, progress);
        logger.info("C-STORE folder {} from {} >> {} return DICOM Status: {}, Error: {}", path, sourceAETitle, target, state.getStatus(), state.getErrorMessage());
        return Status.Success == state.getStatus();
    }

    private List<String> getFiles(String path) {
        List<String> files = new ArrayList<>();
        Path filePath = Paths.get(path);

        if (Files.isRegularFile(filePath)) {
            files.add(filePath.toString());
            return files;
        }
        if (Files.isDirectory(filePath)) {
            try (Stream<Path> stream = Files.walk(filePath)) {
                stream.filter(Files::isRegularFile)
                        .forEach(file -> files.add(file.toString()));
            } catch (IOException e) {
                logger.error("Error walking through directory {}", path, e);
            }
        }
        return files;
    }

}
