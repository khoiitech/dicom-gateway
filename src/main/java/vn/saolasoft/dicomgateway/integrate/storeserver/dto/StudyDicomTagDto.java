package vn.saolasoft.dicomgateway.integrate.storeserver.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.saolasoft.core.application.dto.Dto;

import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
public class StudyDicomTagDto extends Dto {

    private String storeId;

    private String studyInstanceUID;

    private String patientID;

    private String patientName;

    private String patientSex;

    private String patientBirthDate;

    private String accessionNumber;

    private String studyDate;

    private String studyTime;

    private String publicStudyUID;

    private Integer storeNumOfStudies;

    private Integer storeSize;

    private Integer studyNumOfSeries;

    private Integer studyNumOfInstances;

    private Integer studySize;

    private Boolean stable;

    private String modalityType;

    private Set<String> modalitiesInStudy;
}
