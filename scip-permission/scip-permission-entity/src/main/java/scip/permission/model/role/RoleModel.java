package scip.permission.model.role;

import io.swagger.annotations.ApiModelProperty;
import scip.util.treeutil.SumTree;
import scip.util.treeutil.SumTree2;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class RoleModel extends SumTree<RoleModel> {

    @ApiModelProperty(value = "名称")
    private String fullName;
    @ApiModelProperty(value = "编码")
    private String enCode;
    @ApiModelProperty(value = "角色类型")
    private String type;
    @ApiModelProperty(value = "备注")
    private String description;
    @ApiModelProperty(value = "状态")
    private Integer enabledMark;
    @ApiModelProperty(value = "创建时间")
    private Date creatorTime;
    @ApiModelProperty(value = "排序")
    private Long sortCode;
    @ApiModelProperty(value = "数量")
    private Long num;
    @ApiModelProperty(value = "前端解析唯一标识")
    private String onlyId;
    @ApiModelProperty("图标")
    private String icon;


    private String organize;
    @ApiModelProperty(value = "组织id树")
    private List<String> organizeIds;

}
