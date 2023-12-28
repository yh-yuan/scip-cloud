package scip.model.Socials;

import lombok.Data;

/**
 * 流程设计
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class SocialsForm {
    /**
     * 主键
     */
    private String id;
    /**
     * 系统用户id
     */
    private String userId;
    /**
     * 系统用户账号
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
     * 描述
     */
    private String description;
}
