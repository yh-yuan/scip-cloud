package scip.permission.model.role;

import io.swagger.annotations.ApiModelProperty;
import scip.permission.model.permission.PermissionVoBase;
import lombok.Data;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

/**
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class RoleInfoVO extends PermissionVoBase {
    @ApiModelProperty(value = "主键")
    private String id;
    @ApiModelProperty(value = "名称")
    private String fullName;
    @ApiModelProperty(value = "编码")
    private String enCode;
    @ApiModelProperty(value = "组织id数组树")
    private List<LinkedList<String>> organizeIdsTree;
    @ApiModelProperty(value = "全局标识")
    private Integer globalMark;
    @ApiModelProperty(value = "类型")
    private String type;
    @ApiModelProperty(value = "状态")
    private Integer enabledMark;
    @ApiModelProperty(value = "备注")
    private String description;
    @ApiModelProperty(value = "排序")
    private Long sortCode;


}
