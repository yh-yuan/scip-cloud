package scip.engine.model.flowtemplate;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 *
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class FlowTemplateCrForm {
    @NotBlank(message = "流程编码不能为空")
    private String enCode;
    @NotBlank(message = "流程名称不能为空")
    private String fullName;
    @NotNull(message = "流程类型不能为空")
    private Integer type;
    @NotBlank(message = "流程分类不能为空")
    private String category;
    private Integer formType;
    private String icon;
    private String formId;
    private String iconBackground;
    private String description;
    private Integer enabledMark;
    private Long sortCode;
    private String flowTemplateJson;
    private String tempId;

}
