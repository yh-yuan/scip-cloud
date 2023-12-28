package scip;


import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 *
 * 用户信息
 * @版本： V3.2.0
 * @版权： scip
 * @作者： scip
 * @日期： 2021-09-18
 */
@Data
@TableName("base_account")
public class TenantAccountEntity {

    @TableId("F_ID")
    private String id;

    @TableField("F_ACCOUNT")
    private String account;

    @TableField("F_PASSWORD")
    private String password;

    @TableField("F_REALNAME")
    private String realname;

    @TableField("F_GENDER")
    private Integer gender;

    @TableField("F_ISADMINISTRATOR")
    private Integer isadministrator;

    @TableField("F_DESCRIPTION")
    private String description;

    @TableField("F_SORTCODE")
    private Long sortcode;

    @TableField("F_ENABLEDMARK")
    private Integer enabledmark;

    @TableField("F_CREATORTIME")
    private Date creatortime;

    @TableField("F_CREATORUSERID")
    private String creatoruserid;

    @TableField("F_LASTMODIFYTIME")
    private Date lastmodifytime;

    @TableField("F_LASTMODIFYUSERID")
    private String lastmodifyuserid;

    @TableField("F_DELETETIME")
    private Date deletetime;

    @TableField("F_DELETEUSERID")
    private String deleteuserid;

    @TableField("F_DELETEMARK")
    private Integer deletemark;

}
