package scip.permission.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 项目组织关系
 * </p>
 *
 * @author YCZ
 * @since 2023-09-22
 */
@Data
@TableName("base_project_organize_relation")
@ApiModel(value = "ProjectOrganizeRelation对象", description = "项目组织关系")
public class ProjectOrganizeRelationEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 自然主键
     */
    @TableId("F_Id")
    private String id;

    /**
     *
     */
    @TableField("F_Organize_Id")
    private String organizeId;

    /**
     * 对象类型（岗位：position、角色：role）
     */
    @TableField("F_Object_Type")
    private String objectType;

    /**
     * 对象主键
     */
    @TableField("F_Object_Id")
    private String objectId;

    /**
     * 创建时间
     */
    @TableField("F_Creator_Time")
    private Date creatorTime;

    /**
     * 创建用户
     */
    @TableField("F_Creator_User_Id")
    private String creatorUserId;

    /**
     * 租户id
     */
    @TableField("F_TENANTID")
    private String tenantId;


    @TableField("F_Sort_Code")
    private Long fSortCode;

}
