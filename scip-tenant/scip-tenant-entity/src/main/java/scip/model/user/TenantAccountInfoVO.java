package scip.model.user;

import lombok.Data;

import java.util.Date;

/**
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class TenantAccountInfoVO {

    //id
    private String id;
    //账号
    private String account;
    //名称
    private String realName;
    //性别
    private Integer gender;
    //有效标志
    private Integer enabledMark;
    //创建时间
    private Date creatorTime;
    //描述
    private String description;
}
