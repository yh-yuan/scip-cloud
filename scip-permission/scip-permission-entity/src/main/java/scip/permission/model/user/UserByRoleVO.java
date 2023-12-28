package scip.permission.model.user;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author ：scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class UserByRoleVO implements Serializable {
    private String id;
    private Integer enabledMark;
    private String fullName;
    private String type;
    private String headIcon;

    @ApiModelProperty(value = "是否含有子类对象集合")
    private Boolean hasChildren;
    @ApiModelProperty(value = "")
    private Boolean isLeaf;
    @ApiModelProperty("图标")
    private String icon;
    @ApiModelProperty(value = "父节点ID")
    private String parentId;
    @ApiModelProperty(value = "数量")
    private Long num;
    private String organize;
    private Integer gender;

    private List<UserByRoleVO> children;
}
