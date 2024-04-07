package scip.permission.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName(value = "base_tenant")
public class TenantInfoEntity {

    /**
     * 自然主键
     */
    @TableId("F_ID")
    private String fId;
    /**
     * 编号
     */
    @TableField("F_ENCODE")
    private String fEnCode;
    /**
     * 租户类型
     */
    @TableField("F_TYPE")
    private String fType;
    /**
     * 租户状态
     */
    @TableField("F_STATUS")
    private int fStatus;
    /**
     * 名称
     */
    @TableField("F_FULLNAME")
    private String fFullName;
    /**
     * 公司
     */
    @TableField("F_COMPANYNAME")
    private String fCompanyName;
    /**
     * 统一信用代码
     */
    @TableField("F_COMPANYCREDITCODE")
    private String fCompanyCreditCode;
    /**
     * 公司地址
     */
    @TableField("F_ADDRESS")
    private String fAddress;
    /**
     * 联系人
     */
    @TableField("F_CONTACTS")
    private String fContacts;
    /**
     * 联系电话
     */
    @TableField("F_PHONE")
    private String fPhone;
    /**
     * 邮箱
     */
    @TableField("F_EMAIL")
    private String fEmail;
    /**
     * 身份证
     */
    @TableField("F_IDCARD")
    private String fIdCard;
    /**
     * 运行时间
     */
    @TableField("F_STARTTIME")
    private Date fStartTime;
    /**
     * 过期时间
     */
    @TableField("F_EXPIRESTIME")
    private Date fExpiresTime;
    /**
     * 描述
     */
    @TableField("F_DESCRIPTION")
    private String fDescription;
    /**
     * 数据模式
     */
    @TableField("F_DATASCHEMA")
    private String fDataSchema;
    /**
     * 排序
     */
    @TableField("F_SORTCODE")
    private Long fSortCode;
    /**
     * 有效标志
     */
    @TableField("F_ENABLEDMARK")
    private int fEnabledMark;
    /**
     * 创建时间
     */
    @TableField("F_CREATORTIME")
    private Date fCreatorTime;
    /**
     * 创建用户
     */
    @TableField("F_CREATORUSERID")
    private String fCreatorUserId;
    /**
     * 修改时间
     */
    @TableField("F_LASTMODIFYTIME")
    private String fLastModifyTime;
    /**
     * 修改用户
     */
    @TableField("F_LASTMODIFYUSERID")
    private String fLastModifyUserId;
    /**
     * 删除标志
     */
    @TableField("F_DELETEMARK")
    private int fDeleteMark;
    /**
     * 删除时间
     */
    @TableField("F_DELETETIME")
    private Date fDeleteTime;
    /**
     * 删除用户
     */
    @TableField("F_DELETEUSERID")
    private String fDeleteUserId;

}
