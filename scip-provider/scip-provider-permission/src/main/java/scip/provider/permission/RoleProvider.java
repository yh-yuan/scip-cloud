package scip.provider.permission;

import scip.permission.entity.RoleEntity;

/**
 * 使用RPC获取角色
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
public interface RoleProvider {
    /**
     * 信息
     *
     * @param id 主键值
     * @return
     */
    RoleEntity getInfo(String id);
}
