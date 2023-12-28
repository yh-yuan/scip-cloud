package scip.engine.model.flowcandidate;

import scip.engine.model.flowtask.TaskNodeModel;
import lombok.Data;

import java.util.List;

/**
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 */
@Data
public class FlowRejectVO {
    private List<TaskNodeModel> list;
    private Boolean isLastAppro = true;
}
