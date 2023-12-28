package scip.engine.model.flowengine;

import scip.engine.entity.FlowTaskEntity;
import scip.engine.entity.FlowTaskNodeEntity;
import scip.engine.model.flowengine.shuntjson.childnode.ChildNode;
import scip.engine.model.flowengine.shuntjson.nodejson.ChildNodeList;
import scip.engine.model.flowengine.shuntjson.nodejson.ConditionList;
import scip.base.UserInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author ：scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FlowUpdateNode {
    private UserInfo userInfo;
    private FlowTaskEntity flowTask;
    private ChildNode childNodeAll;
    private List<ChildNodeList> nodeListAll;
    private List<ConditionList> conditionListAll;
    private List<FlowTaskNodeEntity> taskNodeList;
    private boolean isSubmit = false;
}
