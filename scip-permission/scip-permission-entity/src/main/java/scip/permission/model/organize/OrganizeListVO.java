package scip.permission.model.organize;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class OrganizeListVO {
    @ApiModelProperty(value = "主键")
    private String id;
    @ApiModelProperty(value = "父主键")
    private String parentId;
    @ApiModelProperty(value = "名称")
    private String fullName;
    @ApiModelProperty(value = "编码")
    private String enCode;
    @ApiModelProperty(value = "备注")
    private String description;
    @ApiModelProperty(value = "状态")
    private Integer enabledMark;
    private Long creatorTime;
    @ApiModelProperty(value = "是否有下级菜单")
    private boolean hasChildren;
    @ApiModelProperty(value = "下级菜单列表")
    private List<OrganizeListVO> children;
    @ApiModelProperty(value = "排序")
    private Long sortCode;
    private String organizeIdTree;
    @ApiModelProperty(value = "")
    private Boolean isLeaf;
    @JSONField(name="category")
    private String type;

    private String icon;

    private String lastFullName;
}
