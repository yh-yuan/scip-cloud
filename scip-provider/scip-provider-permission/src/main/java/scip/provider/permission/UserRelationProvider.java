package scip.provider.permission;

import scip.permission.entity.UserRelationEntity;

import java.util.List;

/**
 * 使用RPC获取用户关系
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
public interface UserRelationProvider {
    /**
     * 根据用户主键获取列表
     *
     * @param userId 用户主键
     * @return
     */
    List<UserRelationEntity> getListByUserId(String userId);
}
