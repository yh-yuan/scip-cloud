package scip.permission.model.position;

import io.swagger.annotations.ApiModelProperty;
import scip.permission.model.permission.PermissionVoBase;
import lombok.Data;

import java.util.List;

/**
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class PositionInfoVO extends PermissionVoBase {
    @ApiModelProperty(value = "id")
    private String id;
    @ApiModelProperty(value = "上级id")
    private String organizeId;
    @ApiModelProperty(value = "岗位名称")
    private String fullName;
    @ApiModelProperty(value = "岗位编码")
    private String enCode;
    @ApiModelProperty(value = "岗位类型")
    private String type;
    @ApiModelProperty(value = "岗位状态")
    private Integer enabledMark;
    @ApiModelProperty(value = "岗位说明")
    private String description;
    @ApiModelProperty(value = "排序")
    private Long sortCode;

    @ApiModelProperty(value = "组织id树")
    private List<String> organizeIdTree;

}
