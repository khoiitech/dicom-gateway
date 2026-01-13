package vn.saolasoft.dicomgateway.transfer.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class TransferBucketDTO {

    private Integer totalSize;

    private Boolean extensible;

    private List<ChunkDTO> chunks;

}
