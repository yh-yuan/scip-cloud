package scip.base.model.read;

import lombok.Data;

import java.util.List;

/**
 *
 * @version V1.0.0
 * @copyright scip
 * @author scip
 *
 */
@Data
public class ReadListVO {
    private String fileName;
    private String id;
    private List<ReadModel> children;
}
