package scip.engine.model.flowtask;

import scip.engine.entity.FlowTaskEntity;
import scip.engine.entity.FlowTaskNodeEntity;
import scip.engine.entity.FlowTaskOperatorEntity;
import scip.engine.model.flowengine.shuntjson.nodejson.ChildNodeList;
import scip.engine.model.flowtask.method.TaskOperatoUser;
import scip.permission.entity.UserEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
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
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FlowAgreeRuleModel {
    private List<FlowTaskOperatorEntity> operatorListAll = new ArrayList<>();
    private TaskOperatoUser taskOperatoUser;
    private FlowTaskEntity flowTask;
    private Boolean reject = false;
    private List<UserEntity> userName = new ArrayList<>();
    private ChildNodeList childNode;
    private List<FlowTaskNodeEntity> taskNodeList = new ArrayList<>();
}
