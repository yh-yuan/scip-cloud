package scip.base.model.dblink;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 数据连接表单对象
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class DbLinkCreUpForm extends DbLinkBaseForm {

    @ApiModelProperty(value = "有效标识")
    @NotNull(message = "必填")
    private boolean enabledMark;

}
