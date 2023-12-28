package scip.service.impl;

import scip.base.UserInfo;
import scip.constant.MsgCode;
import scip.exception.LoginException;
import scip.permission.UserApi;
import scip.permission.entity.UserEntity;
import scip.permission.model.user.UserInfoModel;
import scip.service.UserDetailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static scip.service.impl.UserDetailsByUserIdServiceImpl.USER_TYPE;


/**
 * 使用用户ID获取用户信息
 */
@Service(USER_TYPE)
public class UserDetailsByUserIdServiceImpl implements UserDetailService {

    public static final String USER_TYPE = UserDetailService.USER_DETAIL_PREFIX + "UserId";
    private static final Integer ORDER = 1;

    @Autowired
    private UserApi userApi;

    @Override
    public UserEntity loadUserEntity(UserInfo userInfo) throws LoginException {
        UserEntity userEntity = userApi.getInfoByUserId(new UserInfoModel(userInfo.getUserId(), userInfo.getTenantId(), userInfo.getTenantDbConnectionString(), userInfo.isAssignDataSource()));
        if (userEntity == null) {
            throw new LoginException(MsgCode.LOG003.get());
        }
        return userEntity;
    }

    @Override
    public int getOrder() {
        return ORDER;
    }

}
