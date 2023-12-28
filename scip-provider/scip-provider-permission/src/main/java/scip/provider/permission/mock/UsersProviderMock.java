package scip.provider.permission.mock;

import scip.permission.entity.UserEntity;
import scip.permission.model.user.UserAllModel;
import scip.provider.permission.UsersProvider;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Slf4j
public class UsersProviderMock implements UsersProvider {
    @Override
    public UserEntity getUserByAccount(String account) {
        log.error("获取用户信息接口调用失败");
        return null;
    }

    @Override
    public List<UserAllModel> getAll() {
        return null;
    }

    @Override
    public UserEntity getInfo(String id) {
        return null;
    }

    @Override
    public List<UserEntity> getList() {
        return null;
    }

    @Override
    public boolean update(String id, UserEntity entity) {
        return false;
    }
}
