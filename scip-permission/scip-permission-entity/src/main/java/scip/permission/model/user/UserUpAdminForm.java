package scip.permission.model.user;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 超级管理员设置表单参数
 *
 * @author scip YanYu
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class UserUpAdminForm implements Serializable {

    @ApiModelProperty(value = "超级管理id集合")
    List<String> adminIds;

}
