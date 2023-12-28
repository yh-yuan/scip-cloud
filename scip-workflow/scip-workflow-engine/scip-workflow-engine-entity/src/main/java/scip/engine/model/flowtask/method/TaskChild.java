package scip.engine.model.flowtask.method;

import scip.engine.entity.FlowTaskEntity;
import scip.engine.entity.FlowTaskNodeEntity;
import scip.engine.model.flowbefore.FlowTemplateAllModel;
import scip.engine.model.flowengine.FlowModel;
import scip.engine.model.flowengine.shuntjson.nodejson.ChildNodeList;
import scip.engine.model.flowtask.FlowErrorModel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * @author ：scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaskChild {
    private ChildNodeList childNode;
    private FlowTaskEntity flowTask;
    private List<FlowTaskNodeEntity> flowTaskNodeList = new ArrayList<>();
    private FlowTemplateAllModel templateAllModel;
    private FlowModel flowModel;
    private Boolean verify = true;
    private List<FlowErrorModel> errorList = new ArrayList<>();
}

