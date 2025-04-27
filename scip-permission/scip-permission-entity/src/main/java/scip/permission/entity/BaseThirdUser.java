package scip.permission.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;

/**
 * 第三方同步
 */
@ApiModel(description="第三方同步")
@Data
@TableName(value = "BASE_ThirdUser")
public class BaseThirdUser implements Serializable {
    /**
     * 自然主键
     */
    @TableId(value = "F_ID", type = IdType.INPUT)
    @ApiModelProperty(value="自然主键")
    private String id;

    /**
     * 第三方类型(1:企业微信;2:钉钉)
     */
    @TableField(value = "F_THIRDTYPE")
    @ApiModelProperty(value="第三方类型(1:企业微信;2:钉钉)")
    private Integer thirdtype;

    /**
     * 数据类型(1:组织(公司与部门);2:用户)
     */
    @TableField(value = "F_DATATYPE")
    @ApiModelProperty(value="数据类型(1:组织(公司与部门);2:用户)")
    private Integer datatype;

    /**
     * 系统对象ID
     */
    @TableField(value = "F_SYSOBJID")
    @ApiModelProperty(value="系统对象ID")
    private String sysobjid;

    /**
     * 第三对象ID
     */
    @TableField(value = "F_THIRDOBJID")
    @ApiModelProperty(value="第三对象ID")
    private String thirdobjid;

    /**
     * 同步状态(0:未同步;1:同步成功;2:同步失败)
     */
    @TableField(value = "F_SYNSTATE")
    @ApiModelProperty(value="同步状态(0:未同步;1:同步成功;2:同步失败)")
    private Integer synstate;

    /**
     * 备注
     */
    @TableField(value = "F_DESCRIPTION")
    @ApiModelProperty(value="备注")
    private String description;

    /**
     * 创建时间
     */
    @TableField(value = "F_CREATORTIME")
    @ApiModelProperty(value="创建时间")
    private Date creatortime;

    /**
     * 创建人
     */
    @TableField(value = "F_CREATORUSERID")
    @ApiModelProperty(value="创建人")
    private String creatoruserid;

    /**
     * 修改时间
     */
    @TableField(value = "F_LASTMODIFYTIME")
    @ApiModelProperty(value="修改时间")
    private Date lastmodifytime;

    /**
     * 修改人
     */
    @TableField(value = "F_LASTMODIFYUSERID")
    @ApiModelProperty(value="修改人")
    private String lastmodifyuserid;

    /**
     * 租户id
     */
    @TableField(value = "F_TENANTID")
    @ApiModelProperty(value="租户id")
    private String tenantid;

    private static final long serialVersionUID = 1L;
}