package vn.saolasoft.dicomgateway.transfer.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@NoArgsConstructor
@Getter
@Setter
public class PushCreateDTO {

    @JsonProperty("Compression")
    private String compression;

    @JsonProperty("Buckets")
    private List<List<ChunkDTO>> buckets;

    @JsonProperty("Instances")
    private List<InstanceDTO> instances;

    @Override
    public String toString() {
        return "PushCreateDTO{" +
                "compression='" + compression + '\'' +
                ", buckets=" + buckets +
                ", instances=" + instances +
                '}';
    }
}
