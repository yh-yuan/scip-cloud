package scip.permission.model.user;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * IM获取用户接口
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class ImUserListVo {
    @ApiModelProperty(value = "主键")
    private String id;
    @ApiModelProperty(value = "名称")
    private String realName;
    @ApiModelProperty(value = "用户头像")
    private String headIcon;
    @ApiModelProperty(value = "部门")
    private String department;
    @ApiModelProperty(value = "账号")
    private String account;
}
