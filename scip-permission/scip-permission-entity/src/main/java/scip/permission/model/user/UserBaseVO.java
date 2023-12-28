package scip.permission.model.user;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 用户视图对象基类
 *
 * @author scip YanYu
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class UserBaseVO {

    @ApiModelProperty(value = "主键")
    private String id;
    @ApiModelProperty(value = "账号")
    private String account;
    @ApiModelProperty(value = "名称")
    private String realName;

}
