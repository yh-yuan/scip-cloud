package scip.model.Socials;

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
public class TenantSocialsVo {
    /**
     * 主键
     */
    private String id;
    /**
     * 系统用户id
     */
    private String userId;
    /**
     * 系统用户id
     */
    private String account;
    /**
     * 系统用户账号名称
     */
    private String accountName;
    /**
     * 第三方类型
     */
    private String socialType;
    /**
     * 第三方uuid
     */
    private String socialId;
    /**
     * 第三方账号
     */
    private String socialName;
    /**
     * 租户id
     */
    private String tenantId;
    /**
     * 租户名称
     */
    private String tenantName;
    /**
     * 创建时间
     */
    private Date creatorTime;
    /**
     * 描述
     */
    private String description;
}
