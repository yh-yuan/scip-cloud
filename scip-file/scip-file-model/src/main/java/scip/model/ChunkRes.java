package scip.model;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * @Description: 分片上传响应
 *
 */
@Data
@Builder
public class ChunkRes implements Serializable {

    private List<Integer> chunkNumbers = new ArrayList<>();

    private Boolean merge;
}
