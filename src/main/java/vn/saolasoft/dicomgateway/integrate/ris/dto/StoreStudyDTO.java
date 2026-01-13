package vn.saolasoft.dicomgateway.integrate.ris.dto;

import lombok.Getter;
import lombok.Setter;
import vn.saolasoft.core.application.dto.Dto;

@Getter
@Setter
public class StoreStudyDTO extends Dto {

    private String hospitalID;

    private String departmentID;

    private String aeTitle;

    private String ipAddress;

    private String accessionNumber;

    private String studyInstanceUID;

    private String studyTime;

    private String studyDate;

    private String bodyPartExamined;

    private String referringPhysician;

    private String institutionName;

    private String manufacturerModelName;

    private String stationName;

    private String description;

    private String modalityType;

    private String priority;

    private String operatorName;

    private String gender;

    private String birthDate;

    private String patientId;

    private String patientName;

    private int numOfSeries;

    private int numOfImages;

    private long size;

    private boolean multiframe;

    private Boolean enabled;
}
