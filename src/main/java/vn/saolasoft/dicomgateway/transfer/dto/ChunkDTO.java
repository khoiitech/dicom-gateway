package vn.saolasoft.dicomgateway.transfer.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@NoArgsConstructor
@Getter
@Setter
public class ChunkDTO {

    @JsonProperty("ID")
    private String id;

    @JsonProperty("Offset")
    private Integer offset;

    @JsonProperty("Size")
    private Integer size;

    @Override
    public String toString() {
        return "ChunkDTO{" +
                "id='" + id + '\'' +
                ", offset=" + offset +
                ", size=" + size +
                '}';
    }
}
