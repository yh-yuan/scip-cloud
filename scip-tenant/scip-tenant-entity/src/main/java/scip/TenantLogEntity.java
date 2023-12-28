package scip;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 *
 * baseTenantlog
 * @版本： V1.0.0
 * @版权： scip
 * @作者： scip
 * @日期： 2020-12-17 16:43:00
 */
@Data
@TableName("base_tenantlog")
public class TenantLogEntity {


    @TableId("F_ID")
    private String id;

    @TableField("F_TENANTID")
    private String tenantId;

    @TableField("F_LOGINACCOUNT")
    private String loginAccount;

    @TableField("F_LOGINIPADDRESS")
    private String loginIpaddress;

    @TableField("F_LOGINIPADDRESSNAME")
    private String loginIpaddressName;

    @TableField("F_LOGINSOURCEWEBSITE")
    private String loginSourceBebsite;

    @TableField("F_LOGINTIME")
    private Date loginTime;

    @TableField("F_DESCRIPTION")
    private String descriPtion;
}
