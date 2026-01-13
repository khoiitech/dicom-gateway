package vn.saolasoft.dicomgateway.transfer.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Getter
@Setter
public class InstanceDTO {

    @JsonProperty("ID")
    private String id;

    @JsonProperty("MD5")
    private String md5;

    @JsonProperty("Size")
    private Integer size;

    @Override
    public String toString() {
        return "InstanceDTO{" +
                "id='" + id + '\'' +
                ", md5='" + md5 + '\'' +
                ", size=" + size +
                '}';
    }
}
