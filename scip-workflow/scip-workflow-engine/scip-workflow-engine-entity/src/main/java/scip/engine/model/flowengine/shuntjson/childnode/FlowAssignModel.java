package scip.engine.model.flowengine.shuntjson.childnode;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 解析引擎
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 */
@Data
public class FlowAssignModel {
    /**
     * 节点编码
     */
    private String nodeId;

    /**
     * 传递规则
     */
    private List<RuleListModel> ruleList = new ArrayList<>();

}
