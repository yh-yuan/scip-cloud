package scip.permission.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 *
 * 机构分级管理员
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
@TableName("base_project_organizeadministrator")
public class ProjectOrganizeAdministratorEntity {

    @TableId("F_ID")
    private String id;

    @TableField("F_USERID")
    private String userId;


    @TableField("F_ORGANIZEID")
    private String organizeId;

    @TableField("F_ORGANIZETYPE")
    private String organizeType;

    @TableField("F_THISLAYERADD")
    private Integer thisLayerAdd;

    @TableField("F_THISLAYEREDIT")
    private Integer thisLayerEdit;

    @TableField("F_THISLAYERDELETE")
    private Integer thisLayerDelete;

    @TableField("F_SUBLAYERADD")
    private Integer subLayerAdd;

    @TableField("F_SUBLAYEREDIT")
    private Integer subLayerEdit;

    @TableField("F_SUBLAYERDELETE")
    private Integer subLayerDelete;

    @TableField("F_DESCRIPTION")
    private String description;

    @TableField("F_SORTCODE")
    private Long sortCode;

    @TableField(value = "F_ENABLEDMARK",fill = FieldFill.INSERT)
    private Integer enabledMark;

    @TableField(value = "F_CREATORTIME",fill = FieldFill.INSERT)
    private Date creatorTime;

    @TableField(value = "F_CREATORUSERID",fill = FieldFill.INSERT)
    private String creatorUserId;

    @TableField(value = "F_LASTMODIFYTIME",fill = FieldFill.UPDATE)
    private Date lastModifyTime;

    @TableField(value = "F_LASTMODIFYUSERID",fill = FieldFill.UPDATE)
    private String lastModifyUserId;

    @TableField("F_DELETEMARK")
    private Integer deleteMark;

    @TableField("F_DELETETIME")
    private Date deleteTime;

    @TableField("F_DELETEUSERID")
    private String deleteUserId;

    /**
     * 本层查看权限
     */
    @TableField("F_THISLAYERSELECT")
    private Integer thisLayerSelect;

    /**
     * 子级查看权限
     */
    @TableField("F_SUBLAYERSELECT")
    private Integer subLayerSelect;

    /**
     * 租户id
     */
    @TableField("F_TENANTID")
    private String tenantId;

}
