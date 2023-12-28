package scip.engine.model.flowtemplatejson;

import lombok.Data;


/**
 *
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 */
@Data
public class FlowTemplateJsonListVO {
    private String id;
    private String templateId;
    private String version;
    private String flowTemplateJson;
    private Long creatorTime;
    private String creatorUserId;
    private String creatorUser;
    private Long lastModifyTime;
    private String lastModifyUserId;
    private Integer enabledMark;
}
