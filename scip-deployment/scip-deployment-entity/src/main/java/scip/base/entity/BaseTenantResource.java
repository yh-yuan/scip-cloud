package scip.base.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.sql.Clob;
import java.util.Date;

/**
 * 
 * @TableName base_tenant_resource
 */
@TableName(value ="base_tenant_resource")
@Data
public class BaseTenantResource implements Serializable {
    /**
     * id
     */
    @TableId(value = "F_Id")
    private String id;

    /**
     * 租户关系id
     */
    @TableField(value = "F_TenantNo")
    private String tenantNo;

    /**
     * 资源名称
     */
    @TableField(value = "F_ResourceName")
    private String resourceName;

    /**
     * 资源地址
     */
    @TableField(value = "F_ResourceUrl")
    private String resourceUrl;

    /**
     * 资源版本号
     */
    @TableField(value = "F_ResourceVersion")
    private String resourceVersion;

    /**
     * 资源更新时间
     */
    @TableField(value = "F_ResourceUpdateTime")
    private Date resourceUpdateTime;

    /**
     * 数据
     */
    @TableField(value = "F_Json")
    private String json;

    /**
     * 资源类型
     */
    @TableField(value = "F_ResourceType")
    private String resourceType;

    /**
     * 资源发布时间
     */
    @TableField(value = "F_ResourceReleaseTime")
    private Date resourceReleaseTime;

    /**
     * 发布类型 manual 手动 auto 自动 scheduled 定时
     */
//    @TableField(value = "F_PublishType")
//    private String publishType;

    /**
     * 有效标志
     */
    @TableField(value = "F_EnabledMark")
    private Integer enabledMark;

    /**
     * 创建时间
     */
    @TableField(value = "F_CreatorTime")
    private Date creatorTime;

    /**
     * 创建用户
     */
    @TableField(value = "F_CreatorUserId")
    private String creatorUserId;

    /**
     * 修改时间
     */
    @TableField(value = "F_LastModifyTime")
    private Date lastModifyTime;

    /**
     * 修改用户
     */
    @TableField(value = "F_LastModifyUserId")
    private String lastModifyUserId;

    /**
     * 删除标志
     */
    @TableField(value = "F_DeleteMark")
    private Integer deleteMark;

    /**
     * 删除时间
     */
    @TableField(value = "F_DeleteTime")
    private Date deleteTime;

    /**
     * 删除用户
     */
    @TableField(value = "F_DeleteUserId")
    private String deleteUserId;

    /**
     * 租户id
     */
    @TableField(value = "F_TenantId")
    private String tenantId;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}