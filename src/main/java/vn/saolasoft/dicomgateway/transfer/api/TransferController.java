package vn.saolasoft.dicomgateway.transfer.api;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.saolasoft.dicomgateway.transfer.dto.PushCreateDTO;
import vn.saolasoft.dicomgateway.transfer.dto.TransferResponseDTO;
import vn.saolasoft.dicomgateway.transfer.service.TransferService;

@RestController
@RequestMapping("/saola/transfers")
public class TransferController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final TransferService transferService;

    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    @PostMapping("/push")
    public ResponseEntity<Object> createPush(@RequestBody PushCreateDTO object) {
        try {
            TransferResponseDTO response = transferService.initPush(object);
            return ResponseEntity.ok().body(response);
        } catch (Exception ex) {
            logger.error("Failed to create push: {}", ex.getMessage());
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }


    @PostMapping(path = "/push/{transactionId}/commit")
    public ResponseEntity<Object> createPush(@PathVariable String transactionId) {
        try {
            String response = transferService.commitPush(transactionId);
            return ResponseEntity.ok().body(response);
        } catch (Exception ex) {
            logger.error("Failed to commit push: {}", ex.getMessage());
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    @DeleteMapping(path = "/push/{transactionId}")
    public ResponseEntity<Object> discardPush(@PathVariable String transactionId) {
        try {
            String response = transferService.discardPush(transactionId);
            return ResponseEntity.ok().body(response);
        } catch (Exception ex) {
            logger.error("Failed to discard push: {}", ex.getMessage());
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    @PutMapping(path = "/push/{transactionId}/{bucketId}")
    public ResponseEntity<Object> savePush(@PathVariable String transactionId, @PathVariable Integer bucketId, HttpServletRequest request) throws Exception {
        try {
            String response = transferService.savePush(transactionId, bucketId, request);
            return ResponseEntity.ok().body(response);
        } catch (Exception ex) {
            logger.error("Failed to save push: {}", ex.getMessage());
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }
}
