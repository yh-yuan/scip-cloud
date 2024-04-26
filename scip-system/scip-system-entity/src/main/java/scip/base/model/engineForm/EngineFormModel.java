package scip.base.model.engineForm;

import lombok.Data;

/**
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class EngineFormModel {
    private String id;
    private String fullName;
    private String enCode;
    private Integer enabledMark;
    private Integer deleteMark;
    private String tenantId;
    private String templateId;
    private Integer flowType;
    private Integer formType;
}
