package scip.base.model.printdev.query;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 打印模板-数查询对象
 *
 * @author scip YY
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class PrintDevDataQuery {

    /**
     * 打印模板id
     */
    @NotBlank(message = "必填")
    @ApiModelProperty(value = "打印模板id")
    private String id;

    /**
     * 表单id
     */
    @NotBlank(message = "必填")
    @ApiModelProperty(value = "表单id")
    private String formId;

}
