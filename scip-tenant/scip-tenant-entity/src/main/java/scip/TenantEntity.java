package scip;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 *
 * baseTenant
 * @版本： V1.0.0
 * @版权： scip
 * @作者： scip
 * @日期： 2020-12-17 16:09:07
 */
@Data
@TableName("base_tenant")
public class TenantEntity {

    @TableId("F_ID")
    private String id;

    @TableField("F_ENCODE")
    private String enCode;

    @TableField("F_FULLNAME")
    private String fullName;

    @TableField("F_COMPANYNAME")
    private String comPanyName;

    @TableField("F_EXPIRESTIME")
    private Date expiresTime;

    @TableField("F_DBNAME")
    private String dbName;

    @TableField("F_IPADDRESS")
    private String ipAddress;

    @TableField("F_IPADDRESSNAME")
    private String ipAddressName;

    @TableField("F_SOURCEWEBSITE")
    private String sourceWebsite;

    @TableField("F_DESCRIPTION")
    private String descriPtion;

    @TableField("F_SORTCODE")
    private String sortcode;

    @TableField("F_ENABLEDMARK")
    private String enabledMark;

    @TableField("F_CREATORTIME")
    private Date creatorTime;

    @TableField("F_CREATORUSERID")
    private String creatorUserId;

    @TableField("F_LASTMODIFYTIME")
    private Date lastModifyTime;

    @TableField("F_LASTMODIFYUSERID")
    private String lastmodifyUserId;

    @TableField("F_DELETEMARK")
    private String deleteMark;

    @TableField("F_DELETETIME")
    private Date deleteTime;

    @TableField("F_DELETEUSERID")
    private String deleteUserid;

    /**
     * 数据模式
     */
    @TableField("F_DATASCHEMA")
    private Integer dataSchema;
}
