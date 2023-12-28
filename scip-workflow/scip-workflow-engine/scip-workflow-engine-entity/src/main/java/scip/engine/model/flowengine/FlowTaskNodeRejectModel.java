package scip.engine.model.flowengine;

import lombok.Data;

/**
 *
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class FlowTaskNodeRejectModel {
    private String id;
    private String nodeCode;
    private String nodeName;
    private String completion;
    private Integer state;
    private String nodeNext;
}
