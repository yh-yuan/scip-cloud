package scip.base.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 *
 * 表单权限
 * 版本： V1.0.0
 * 版权： scip
 * 作者： scip
 * 日期： 2021-09-14
 */
@Data
@TableName("base_moduleform")
public class ModuleFormEntity {
    /**
     * 表单主键
     */
    @TableId("F_ID")
    private String id;

    /**
     * 表单上级
     */
    @TableField("F_PARENTID")
    private String parentId;

    /**
     * 表单名称
     */
    @TableField("F_FULLNAME")
    private String fullName;

    /**
     * 表单编码
     */
    @TableField("F_ENCODE")
    private String enCode;

    /**
     * 扩展属性
     */
    @TableField("F_PROPERTYJSON")
    private String propertyJson;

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
     * 字段规则 主从
     */
    @TableField("F_FIELDRULE")
    private Integer fieldRule;

    /**
     * 绑定表格Id
     */
    @TableField("F_BINDTABLE")
    private String bindTable;

    /**
     * 子表规则key
     */
    @TableField("F_CHILDTABLEKEY")
    private String childTableKey;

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
