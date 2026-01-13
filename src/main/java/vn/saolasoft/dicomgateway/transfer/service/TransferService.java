package vn.saolasoft.dicomgateway.transfer.service;

import jakarta.servlet.http.HttpServletRequest;
import vn.saolasoft.dicomgateway.transfer.dto.PushCreateDTO;
import vn.saolasoft.dicomgateway.transfer.dto.TransferResponseDTO;

public interface TransferService {

    TransferResponseDTO initPush(PushCreateDTO object);

    String commitPush(String transactionId);

    String discardPush(String transactionId);

    String savePush(String transactionId, Integer bucketId, HttpServletRequest request);
}
