package scip.onlinedev.model;

import lombok.Data;

/**
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class DataInfoVO {
    private String formData;
    private String columnData;
    private String appColumnData;
    private String webType;
    private String flowTemplateJson;
    private String flowEnCode;
    private String flowId;
    private String fullName;
    private Integer enableFlow;
}
