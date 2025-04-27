package scip.granter;

import cn.dev33.satoken.context.SaHolder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;
import scip.base.ActionResult;
import scip.base.UserInfo;
import scip.constant.MsgCode;
import scip.consts.AuthConsts;
import scip.consts.DeviceType;
import scip.exception.LoginException;
import scip.message.UserDeviceApi;
import scip.message.entity.UserDeviceEntity;
import scip.model.*;
import scip.permission.SocialsUserApi;
import scip.permission.UserApi;
import scip.permission.entity.TenantInfoEntity;
import scip.permission.entity.UserEntity;
import scip.permission.mapper.TenantInfoMapper;
import scip.permission.model.user.UserUpdateModel;
import scip.service.impl.UserDetailsByUserAccountServiceImpl;
import scip.util.*;
import scip.util.data.DataSourceContextHolder;
import scip.utils.LoginHolder;

import java.util.Date;
import java.util.Map;
import java.util.Objects;

import static scip.granter.PasswordTokenGranter.GRANT_TYPE;


/**
 * 账号密码认证
 *
 * @author scip开发平台组
 * @user
 * @copyright 上海建科
 *
 */
@Slf4j
@Component("passwordNoCode")
public class PasswordTokenNoCodeGranter extends PasswordTokenGranter {

    @Autowired
    private UserDetailsServiceBuilder userDetailsServiceBuilder;

    @Override
    protected void preAuthenticate(LoginForm loginForm, UserInfo userInfo, BaseSystemInfo sysConfigInfo) throws LoginException {
        //验证密码
        UserEntity userEntity = userDetailsServiceBuilder.getUserDetailService(UserDetailsByUserAccountServiceImpl.USER_TYPE).loadUserEntity(userInfo);
        try {
            authenticate(loginForm, userEntity);
            userInfo.setUserId(userEntity.getId());
            userInfo.setTenantId(userEntity.getTenantId());
        } catch (Exception e) {
            authenticateFailure(userEntity, sysConfigInfo);
            throw e;
        }
        LoginHolder.setUserEntity(userEntity);
    }
}
