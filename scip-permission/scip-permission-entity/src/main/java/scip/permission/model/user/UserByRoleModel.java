package scip.permission.model.user;

import lombok.Data;

import java.io.Serializable;

/**
 * @author ：scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class UserByRoleModel implements Serializable {
    /**
     * 关键字
     */
    private String keyword;

    /**
     * 组织id
     */
    private String organizeId;

    /**
     * 角色id
     */
    private String roleId;

}
