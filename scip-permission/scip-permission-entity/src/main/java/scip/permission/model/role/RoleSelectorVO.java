package scip.permission.model.role;

import io.swagger.annotations.ApiModelProperty;
import scip.util.treeutil.SumTree;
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
public class RoleSelectorVO {

    @ApiModelProperty(value = "ID")
    private String id;
    @ApiModelProperty(value = "名称")
    private String fullName;
    @ApiModelProperty(value = "类型")
    private String type;
    @ApiModelProperty(value = "数量")
    private Long num;
    @ApiModelProperty(value = "前端解析唯一标识")
    private String onlyId;
    @ApiModelProperty(value = "父节点ID")
    private String parentId;
    @ApiModelProperty(value = "子类对象集合")
    private List<RoleSelectorVO> children;
    @ApiModelProperty(value = "是否含有子类对象集合")
    private Boolean hasChildren;
    @ApiModelProperty(value = "")
    private Boolean isLeaf;
    @ApiModelProperty("图标")
    private String icon;


    private String organize;
    @ApiModelProperty(value = "组织id树")
    private List<String> organizeIds;

}
