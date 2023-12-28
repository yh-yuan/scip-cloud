package scip.permission.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 组织关系
 * </p>
 *
 * @author YanYu
 * @since 2022-01-19
 */
@Data
@TableName("base_organize_relation")
@ApiModel(value = "OrganizeRelation对象", description = "组织关系")
public class OrganizeRelationEntity implements Serializable {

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

}
