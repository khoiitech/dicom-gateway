package vn.saolasoft.dicomgateway.storescu;

import org.weasis.dicom.param.DicomNode;

public interface CStoreService {
    boolean store(String path, DicomNode target);
}
