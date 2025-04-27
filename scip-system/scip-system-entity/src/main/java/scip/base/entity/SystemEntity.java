package scip.base.entity;

import cn.hutool.core.date.DateTime;
import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 系统
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
@TableName("base_system")
public class SystemEntity {
    /**
     * 功能主键
     */
    @TableId("F_ID")
    private String id;

    /**
     * 系统名称
     */
    @TableField("F_FULLNAME")
    private String fullName;

    /**
     * 系统编号
     */
    @TableField("F_ENCODE")
    private String enCode;

    /**
     * 是否是主系统（0-不是，1-是）
     */
    @TableField("F_ISMAIN")
    private Integer isMain = 0;

    /**
     * 系统图标
     */
    @TableField("F_ICON")
    private String icon;

    /**
     * 系统图标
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
    private Integer enabledMark=0;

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
     * 租户id
     */
    @TableField("F_TENANTID")
    private String tenantId;

    /**
     * 模板id
     */
    @TableField("F_TemplateId")
    private String templateId;

    /**
     * 系统上线日期
     */
    @TableField("F_STARTTIME")
    private Date startTime;

    /**
     * 系统下线日期
     */
    @TableField("F_EXPIRESTIME")
    private Date expiresTime;

    /**
     * 系统研发时间
     */
    @TableField("F_DEVELOPTIME")
    private Date developTime;

    /**
     * 外链地址
     */
    @TableField("F_URLADDRESS")
    private String urlAddress;
    /**
     * 外链地址
     */
    @TableField("F_APPADDRESS")
    private String appAddress;
    /**
     * 接口认证id
     */
    @TableField("F_InterfaceoauthId")
    private String interfaceoauthId;
}
