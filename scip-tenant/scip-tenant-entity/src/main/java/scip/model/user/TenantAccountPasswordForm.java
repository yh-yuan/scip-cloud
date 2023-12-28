package scip.model.user;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


/**
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class TenantAccountPasswordForm {
    @ApiModelProperty(value = "当前登录账号")
    private String account;
    @ApiModelProperty(value = "新密码")
    private String userPassword;
}
