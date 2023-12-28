package scip.permission.model.user;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 类功能
 *
 * @author scip YanYu
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class UserSettingForm {

    @ApiModelProperty(value = "主要类型")
    private String majorType;
    @ApiModelProperty(value = "主要Id")
    private String majorId;

    @ApiModelProperty(value = "菜单类型")
    private Integer menuType;

}
