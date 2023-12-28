package scip.permission.model.permission;

import io.swagger.annotations.ApiModelProperty;
import scip.util.treeutil.SumTree;
import lombok.Data;


/**
 * 个人信息设置 我的组织/我的岗位/（我的角色：暂无）
 *
 * @author scip YanYu
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class PermissionModel extends SumTree {

    @ApiModelProperty(value = "名称")
    private String fullName;
    @ApiModelProperty(value = "id")
    private String id;
    @ApiModelProperty(value = "是否为默认")
    private Boolean isDefault;

}
