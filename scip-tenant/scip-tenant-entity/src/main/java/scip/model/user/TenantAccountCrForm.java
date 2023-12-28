package scip.model.user;

import lombok.Data;

/**
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class TenantAccountCrForm {

    //账号
    private String account;
    //名称
    private String realName;
    //性别
    private Integer gender;
    //有效标志
    private Integer enabledMark;
    //描述
    private String description;
}
