package scip.engine.model.flowengine.shuntjson.childnode;

import lombok.Data;

/**
 * 解析引擎
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class RuleListModel {
    /**
     * 父字段
     **/
    private String parentField;
    /**
     * 子字段
     **/
    private String childField;
}
