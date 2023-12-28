package scip.message.model.sendmessageconfig;

import lombok.Data;

/**
 * 解析引擎
 *
 * @author scip开发平台组
 * @version V1.0.0
 * @copyright 上海建科
 */
@Data
public class MsgTemplateJsonModel {

    public String field;
    public String fieldName;
    public String relationField;
    private String id;
    private Boolean isSubTable = false;
    private String msgTemplateId;

}
