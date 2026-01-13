package vn.saolasoft.dicomgateway.event;

import org.dcm4che3.data.Attributes;
import org.dcm4che3.data.Tag;
import org.dcm4che3.io.DicomInputStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import vn.saolasoft.dicomgateway.event.dto.Event;
import vn.saolasoft.dicomgateway.integrate.ris.dto.StoreStudyDTO;
import vn.saolasoft.dicomgateway.integrate.storeserver.dto.StudyDicomTagDto;
import vn.saolasoft.dicomgateway.module.application.dto.ApplicationDTO;
import vn.saolasoft.dicomgateway.module.application.dto.ApplicationType;
import vn.saolasoft.dicomgateway.module.application.service.ApplicationService;
import vn.saolasoft.dicomgateway.module.queue.dto.EventQueueDTO;
import vn.saolasoft.dicomgateway.module.queue.dto.EventType;
import vn.saolasoft.dicomgateway.module.queue.service.EventQueueService;
import vn.saolasoft.dicomgateway.util.Caller;
import vn.saolasoft.dicomgateway.util.ObjectMapperUtil;
import vn.saolasoft.dicomgateway.util.TransactionStatus;
import vn.saolasoft.dicomgateway.util.URIUtil;

import java.io.File;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class EventListenerCentralize {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final ApplicationService applicationService;

    private final EventQueueService eventQueueService;

    private final String uploadPath;

    public EventListenerCentralize(ApplicationService applicationService,
                                   EventQueueService eventQueueService,
                                   @Value("${dicom.temp.baseDir}") String uploadPath) {
        this.applicationService = applicationService;
        this.eventQueueService = eventQueueService;
        this.uploadPath = URIUtil.ensureTrailingSlash(uploadPath);
    }

    @EventListener
    public void onApplicationEvent(final Event event) {
        processEvent(event);
    }

    private void processEvent(Event event) {
        List<ApplicationDTO> apps = applicationService.getAllEnabledApplications();

        // Push event to all applications
        apps.forEach(app -> {
            try {
                EventQueueDTO queue = new EventQueueDTO();
                queue.setApplicationId(app.getId());
                queue.setTransactionId(event.getTransactionId());
                queue.setNumberOfRetries(0);
                queue.setScheduledTime(LocalDateTime.now());
                queue.setStatus(TransactionStatus.NOT_STARTED);
                queue.setType(ApplicationType.DICOM_SCP.equals(app.getType()) ? EventType.DICOM_TRANSFER : EventType.METADATA_TRANSFER);

                buildMetadata(queue, app);

                eventQueueService.create(queue, Caller.system());
            } catch (Exception ex) {
                logger.error("Failed to process event", ex);
            }
        });
    }

    private void buildRISMetadata(Attributes attributes, EventQueueDTO queue, int totalFiles) {
        StoreStudyDTO study = new StoreStudyDTO();

        study.setAccessionNumber(attributes.getString(Tag.AccessionNumber));
        study.setStudyInstanceUID(attributes.getString(Tag.StudyInstanceUID));
        study.setStudyTime(attributes.getString(Tag.StudyTime));
        study.setStudyDate(attributes.getString(Tag.StudyDate));
        study.setBodyPartExamined(attributes.getString(Tag.BodyPartExamined));
        study.setReferringPhysician(attributes.getString(Tag.ReferringPhysicianName));
        study.setInstitutionName(attributes.getString(Tag.InstitutionName));
        study.setManufacturerModelName(attributes.getString(Tag.ManufacturerModelName));
        study.setStationName(attributes.getString(Tag.StationName));
        study.setDescription(attributes.getString(Tag.StudyDescription));
        study.setModalityType(attributes.getString(Tag.Modality));
        study.setPriority(attributes.getString(Tag.Priority));
        study.setGender(attributes.getString(Tag.PatientSex));
        study.setBirthDate(attributes.getString(Tag.PatientBirthDate));
        study.setPatientId(attributes.getString(Tag.PatientID));
        study.setPatientName(attributes.getString(Tag.PatientName));
        study.setNumOfImages(totalFiles);

        queue.setPayload(ObjectMapperUtil.getInstance().toJson(study));
    }

    private void buildStoreServerMetadata(Attributes attributes, EventQueueDTO queue, ApplicationDTO app) {
        StudyDicomTagDto study = new StudyDicomTagDto();

        study.setStoreId(app.getAeTitle());
        study.setAccessionNumber(attributes.getString(Tag.AccessionNumber));
        study.setStudyInstanceUID(attributes.getString(Tag.StudyInstanceUID));
        study.setPublicStudyUID(attributes.getString(Tag.StudyInstanceUID));
        study.setStudyTime(attributes.getString(Tag.StudyTime));
        study.setStudyDate(attributes.getString(Tag.StudyDate));
        study.setModalityType(attributes.getString(Tag.Modality));
        study.setPatientSex(attributes.getString(Tag.PatientSex));
        study.setPatientBirthDate(attributes.getString(Tag.PatientBirthDate));
        study.setPatientID(attributes.getString(Tag.PatientID));
        study.setPatientName(attributes.getString(Tag.PatientName));

        queue.setPayload(ObjectMapperUtil.getInstance().toJson(study));
    }

    private void buildMetadata(EventQueueDTO queue, ApplicationDTO app) {
        if (!queue.getType().equals(EventType.METADATA_TRANSFER)) return;

        // Read first file and construct metadata
        File folder = new File(uploadPath + queue.getTransactionId());
        File[] files = folder.listFiles();
        if (files == null || files.length == 0) {
            logger.error("No files found in folder {}", folder.getAbsolutePath());
            return;
        }
        try (DicomInputStream dis = new DicomInputStream(files[0])) {
            Attributes attributes = dis.readDatasetUntilPixelData(); // Only read metadata, not pixel data (increase memory)

            if (ApplicationType.RIS.equals(app.getType())) {
                buildRISMetadata(attributes, queue, files.length);
            } else if (ApplicationType.STORE_SERVER.equals(app.getType())) {
                buildStoreServerMetadata(attributes, queue, app);
            }
        } catch (Exception ex) {
            logger.error("Failed to build metadata", ex);
        }
    }
}
