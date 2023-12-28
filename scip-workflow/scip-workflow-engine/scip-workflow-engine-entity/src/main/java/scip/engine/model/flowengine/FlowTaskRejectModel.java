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
public class FlowTaskRejectModel {
    private String id;
    private String thisStep;
    private String thisStepId;
    private Integer status;
    private String nodeNext;
    private Integer completion;
}
