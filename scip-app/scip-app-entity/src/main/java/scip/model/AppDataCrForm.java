package scip.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * app常用数据
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class AppDataCrForm {
    @NotBlank(message = "必填")
    @ApiModelProperty(value = "应用类型")
    private String objectType;
    @NotBlank(message = "必填")
    @ApiModelProperty(value = "应用主键")
    private String objectId;
    @ApiModelProperty(value = "数据")
    private String objectData;

    private String systemId;
}
