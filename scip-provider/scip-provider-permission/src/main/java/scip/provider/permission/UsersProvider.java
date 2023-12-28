package scip.provider.permission;

import scip.permission.entity.UserEntity;
import scip.permission.model.user.UserAllModel;

import java.util.List;

/**
 * 使用RPC获取用户
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
public interface UsersProvider {

    /**
     * 通过account返回user实体
     *
     * @param account 账户
     * @return
     */
    UserEntity getUserByAccount(String account);

    /**
     * 获取所有用户信息
     * @return
     */
    List<UserAllModel> getAll();

    /**
     * 信息
     *
     * @param id 主键值
     * @return
     */
    UserEntity getInfo(String id);

    /**
     * 列表
     *
     * @return
     */
    List<UserEntity> getList();

    /**
     * 更新
     *
     * @param id     主键值
     * @param entity 实体对象
     */
    boolean update(String id, UserEntity entity);

}
