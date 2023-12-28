package scip.engine.model.flowtask;

import scip.engine.entity.FlowTaskEntity;
import scip.engine.model.flowengine.shuntjson.nodejson.ChildNodeList;
import scip.engine.model.flowengine.shuntjson.nodejson.ConditionList;
import scip.base.UserInfo;
import scip.permission.entity.UserEntity;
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
public class FlowConditionModel {
    private String data;
    private String nodeId;
    private UserInfo userInfo;
    private UserEntity userEntity;
    private FlowTaskEntity flowTaskEntity;
    private List<ChildNodeList> childNodeListAll;
    private List<ConditionList> conditionListAll;
}
