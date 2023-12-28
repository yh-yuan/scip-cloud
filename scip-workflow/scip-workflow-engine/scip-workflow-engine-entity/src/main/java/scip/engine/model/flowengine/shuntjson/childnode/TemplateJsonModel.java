package scip.engine.model.flowengine.shuntjson.childnode;

import lombok.Data;

/**
 * 解析引擎
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 */
@Data
public class TemplateJsonModel {

    public String field;
    public String fieldName;
    public String relationField;
    private String id;
    private Boolean isSubTable = false;
    private String msgTemplateId;

}
