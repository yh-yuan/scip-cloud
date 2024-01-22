package scip.base.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 数据权限方案
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
@TableName("base_moduledataauthorizescheme")
public class ModuleDataAuthorizeSchemeEntity implements Serializable {
    /**
     * 方案主键
     */
    @TableId("F_ID")
    private String id;

    /**
     * 方案编码
     */
    @TableField("F_ENCODE")
    private String enCode;

    /**
     * 方案名称
     */
    @TableField("F_FULLNAME")
    private String fullName;

    /**
     * 条件规则Json
     */
    @TableField("F_CONDITIONJSON")
    private String conditionJson;

    /**
     * 条件规则描述
     */
    @TableField("F_CONDITIONTEXT")
    private String conditionText;

    /**
     * 描述
     */
    @TableField("F_DESCRIPTION")
    private String description;

    /**
     * 排序码
     */
    @TableField("F_SORTCODE")
    private Long sortCode;

    /**
     * 有效标志
     */
    @TableField("F_ENABLEDMARK")
    private Integer enabledMark;

    /**
     * 创建时间
     */
    @TableField(value = "F_CREATORTIME",fill = FieldFill.INSERT)
    private Date creatorTime;

    /**
     * 创建用户
     */
    @TableField(value = "F_CREATORUSERID",fill = FieldFill.INSERT)
    private String creatorUserId;

    /**
     * 修改时间
     */
    @TableField(value = "F_LASTMODIFYTIME",fill = FieldFill.UPDATE)
    private Date lastModifyTime;

    /**
     * 修改用户
     */
    @TableField(value = "F_LASTMODIFYUSERID",fill = FieldFill.UPDATE)
    private String lastModifyUserId;

    /**
     * 删除标志
     */
    @TableField("F_DELETEMARK")
    private Integer deleteMark;

    /**
     * 删除时间
     */
    @TableField("F_DELETETIME")
    private Date deleteTime;

    /**
     * 删除用户
     */
    @TableField("F_DELETEUSERID")
    private String deleteUserId;

    /**
     * 功能主键
     */
    @TableField("F_MODULEID")
    private String moduleId;

    /**
     * 全部数据标识
     */
    @TableField("F_ALLDATA")
    private Integer allData;

    /**
     * 租户id
     */
    @TableField("F_TENANTID")
    private String tenantId;

    /**
     * 模板id
     */
    @TableField("F_TemplateId")
    private String templateId;
}
