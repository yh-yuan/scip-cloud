package scip.base.model.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class FormBatchForm {
    @ApiModelProperty(value = "菜单id")
    @NotBlank(message = "必填")
    private String moduleId;
    @ApiModelProperty(value = "数据")
    private Object formJson;
    private Long sortCode;
    private Integer fieldRule;
    private String bindTable;
}
