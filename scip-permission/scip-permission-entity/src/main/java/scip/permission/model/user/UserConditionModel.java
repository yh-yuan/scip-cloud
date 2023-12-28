package scip.permission.model.user;

import scip.base.Pagination;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author ：scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class UserConditionModel implements Serializable {

    /**
     * 部门id
     */
    private List<String> departIds;

    /**
     * 岗位id
     */
    private List<String> positionIds;

    /**
     * 用户id
     */
    private List<String> userIds;

    /**
     * 角色Id
     */
    private List<String> roleIds;

    /**
     * 分组Id
     */
    private List<String> groupIds;

    /**
     * 类型
     */
    private String type;

    private Pagination pagination;

}
