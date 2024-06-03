package scip.base.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;

@ApiModel(description="base_api")
@Data
@TableName(value = "base_api")
public class BaseApiEntity implements Serializable {
    @TableId(value = "F_Id", type = IdType.INPUT)
    @ApiModelProperty(value="")
    private String id;

    /**
     * 所属菜单
     */
    @TableField(value = "F_MenuId")
    @ApiModelProperty(value="所属菜单")
    private String menuid;

    /**
     * 级联属性
     */
    @TableField(value = "F_ObjectId")
    @ApiModelProperty(value="级联属性")
    private String objectid;

    /**
     * 业务系统
     */
    @TableField(value = "F_SystemId")
    @ApiModelProperty(value="业务系统")
    private String systemid;

    /**
     * 接口名称
     */
    @TableField(value = "F_ApiName")
    @ApiModelProperty(value="接口名称")
    private String apiname;

    /**
     * 接口关键词
     */
    @TableField(value = "F_KeyWord")
    @ApiModelProperty(value="接口关键词")
    private String keyword;

    /**
     * 接口路径
     */
    @TableField(value = "F_ApiAddress")
    @ApiModelProperty(value="接口路径")
    private String apiaddress;

    /**
     * 排序
     */
    @TableField(value = "F_TheOrder")
    @ApiModelProperty(value="排序")
    private Integer theorder;

    /**
     * 有效标志
     */
    @TableField(value = "F_EnabledMark")
    @ApiModelProperty(value="有效标志")
    private Integer enabledmark;

    /**
     * 删除标志
     */
    @TableField(value = "F_DeleteMark")
    @ApiModelProperty(value="删除标志")
    private Integer deletemark;

    /**
     * 删除时间
     */
    @TableField(value = "F_DeleteTime")
    @ApiModelProperty(value="删除时间")
    private Date deletetime;

    /**
     * 删除用户
     */
    @TableField(value = "F_DeleteUserId")
    @ApiModelProperty(value="删除用户")
    private String deleteuserid;

    /**
     * 创建时间
     */
    @TableField(value = "F_CreatorTime")
    @ApiModelProperty(value="创建时间")
    private Date creatortime;

    /**
     * 创建用户
     */
    @TableField(value = "F_CreatorUserId")
    @ApiModelProperty(value="创建用户")
    private String creatoruserid;

    /**
     * 修改时间
     */
    @TableField(value = "F_LastModifyTime")
    @ApiModelProperty(value="修改时间")
    private Date lastmodifytime;

    /**
     * 修改用户
     */
    @TableField(value = "F_LastModifyUserId")
    @ApiModelProperty(value="修改用户")
    private String lastmodifyuserid;

    /**
     * 租户id
     */
    @TableField(value = "F_TenantId")
    @ApiModelProperty(value="租户id")
    private String tenantid;

    private static final long serialVersionUID = 1L;
}