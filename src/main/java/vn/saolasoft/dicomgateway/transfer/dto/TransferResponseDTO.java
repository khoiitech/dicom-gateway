package vn.saolasoft.dicomgateway.transfer.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class TransferResponseDTO {

    @JsonProperty("ID")
    private String id;

    @JsonProperty("Path")
    private String path;

    public TransferResponseDTO(String id, String path) {
        this.id = id;
        this.path = path;
    }

}
