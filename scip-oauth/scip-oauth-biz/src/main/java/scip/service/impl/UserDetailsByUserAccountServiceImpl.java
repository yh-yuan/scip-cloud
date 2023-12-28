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

import static scip.service.impl.UserDetailsByUserAccountServiceImpl.USER_TYPE;

/**
 * 默认使用用户名获取用户信息
 */
@Service(USER_TYPE)
public class UserDetailsByUserAccountServiceImpl implements UserDetailService {

    public static final String USER_TYPE = UserDetailService.USER_DETAIL_PREFIX + "UserAccount";

    @Autowired
    private UserApi userApi;

    @Override
    public UserEntity loadUserEntity(UserInfo userInfo) throws LoginException {
//        UserEntity userEntity = userApi.getInfoByAccount(new UserInfoModel(userInfo.getUserAccount(), userInfo.getTenantId(), userInfo.getTenantDbConnectionString(), userInfo.isAssignDataSource()));
        UserEntity userEntity=userApi.getInfoByAccount(userInfo.getUserAccount());
        if (userEntity == null) {
            throw new LoginException(MsgCode.LOG003.get());
        }
        return userEntity;
    }


    @Override
    public int getOrder() {
        return Integer.MAX_VALUE;
    }

}
