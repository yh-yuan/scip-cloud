package scip.base.model.dbtable.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 表字段表单信息
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class DbFieldForm {

    @NotBlank(message = "必填")
    @ApiModelProperty(value = "字段名")
    private String field;

    @NotBlank(message = "必填")
    @ApiModelProperty(value = "字段说明")
    private String fieldName;

    @NotBlank(message = "必填")
    @ApiModelProperty(value = "数据类型")
    private String dataType;

    @NotBlank(message = "必填")
    @ApiModelProperty(value = "数据长度")
    private String dataLength;

    @NotNull(message = "必填")
    @ApiModelProperty(value = "允许空")
    private Integer allowNull;

    @NotBlank(message = "必填")
    @ApiModelProperty(value = "插入位置")
    private String index;

    @ApiModelProperty(value = "主键")
    private Integer primaryKey;

}
