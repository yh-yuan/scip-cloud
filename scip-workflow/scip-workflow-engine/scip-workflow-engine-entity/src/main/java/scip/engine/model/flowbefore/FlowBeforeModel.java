package scip.engine.model.flowbefore;

import lombok.Data;

/**
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class FlowBeforeModel {
    private String taskNodeId;
    private String taskOperatorId;
    private String flowId;
    private String id;
}
