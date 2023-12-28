package scip.permission.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 组织机构
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
@TableName("base_project_organize")
public class ProjectOrganizeEntity extends PermissionEntityBase{

    /**
     * 机构上级
     */
    @TableField("F_PARENTID")
    private String parentId;

    /**
     * 机构分类
     */
    @TableField("F_CATEGORY")
    private String category;

    /**
     * 机构主管
     */
    @TableField("F_MANAGERID")
    private String manager;

    /**
     * 父级组织
     */
    @TableField("F_ORGANIZEIDTREE")
    private String organizeIdTree;

    /**
     * 租户id
     */
    @TableField("F_TENANTID")
    private String tenantId;

}
