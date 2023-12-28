package scip.engine.model.flowengine;

import scip.engine.entity.FlowTaskEntity;
import scip.engine.entity.FlowTaskNodeEntity;
import scip.engine.entity.FlowTaskOperatorEntity;
import scip.engine.model.flowengine.shuntjson.nodejson.ChildNodeList;
import scip.base.UserInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
public class FlowOperator {
    private UserInfo userInfo;
    private FlowModel flowModel;
    private FlowTaskEntity flowTask;
    private List<ChildNodeList> nodeList;
    private List<FlowTaskNodeEntity> taskNodeListAll;
    private List<FlowTaskOperatorEntity> operatorListAll;
    private boolean reject = false;
    private Map<String, List<String>> asyncTaskList= new HashMap<>();
    private Map<String, List<String>> nodeTaskIdList= new HashMap<>();
}
