package scip.granter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.ObjectUtils;
import scip.base.ActionResult;
import scip.base.UserInfo;
import scip.consts.DeviceType;
import scip.exception.LoginException;
import scip.granter.AbstractTokenGranter;
import scip.permission.entity.TenantInfoEntity;
import scip.permission.mapper.TenantInfoMapper;
import scip.service.impl.UserDetailsByUserAccountServiceImpl;
import scip.service.impl.UserDetailsByUserIdServiceImpl;
import scip.model.BaseSystemInfo;
import scip.model.LoginVO;
import scip.util.UserProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

import static scip.granter.TempUserTokenGranter.GRANT_TYPE;


/**
 * 临时用户认证
 * @user N
 * @author scip开发平台组
 * @copyright 上海建科
 *
 */
@Slf4j
@Component(GRANT_TYPE)
public class TempUserTokenGranter extends AbstractTokenGranter {

    public static final String GRANT_TYPE = "tempuser";
    public static final Integer ORDER = 4;
    private static final String URL_LOGIN = "";


    public TempUserTokenGranter(){
        super(URL_LOGIN);
    }

    @Autowired
    private TenantInfoMapper tenantInfoMapper;
    /**
     *
     * @param loginParameters {userId, tenantId}
     * @return
     * @param <T>
     * @throws LoginException
     */
    @Override
    public ActionResult granter(Map<String, String> loginParameters) throws LoginException {
//        String token = loginParameters.get("token");
        //todo验证是否由内部发起
//        if(!UserProvider.isValidInnerToken(token)){
//            throw new LoginException("不允许访问此登录接口");
//        }
        String userId = loginParameters.get("userId");
        String tenantId = loginParameters.get("tenantId");
        String loginName=loginParameters.get("userName");
//        //尝试获取已经登录的用户信息
//        UserInfo userInfo = UserProvider.getUser(userId, tenantId);
//        if(userInfo.getUserId() != null){
//            return ActionResult.success(getLoginVo(userInfo));
//        }
//        userInfo = new UserInfo();
        UserInfo   userInfo = new UserInfo();
//        userInfo.setUserAccount(tenantId);
        userInfo.setUserId(userId);
        userInfo.setTenantId(tenantId);
        userInfo.setUserAccount(loginName);
        //切换租户
        switchTenant(userInfo);
        //获取系统配置及租户信息
        BaseSystemInfo baseSystemInfo=new BaseSystemInfo();
        if(!ObjectUtils.isEmpty(userInfo) && !ObjectUtils.isEmpty(userInfo.getTenantId())){
            TenantInfoEntity tenantInfo = tenantInfoMapper.queryTenantInfo(userInfo.getTenantId());
            if(!ObjectUtils.isEmpty(tenantInfo)){
                userInfo.setTenantName(tenantInfo.getFFullName());
                userInfo.setTenantCode(tenantInfo.getFEnCode());
                baseSystemInfo = getSysconfig(userInfo);
            }
        }else{
            baseSystemInfo = getSysconfig();
        }


        //登录账号
        super.loginAccount(userInfo, baseSystemInfo);
        //返回登录信息
        LoginVO loginResult = getLoginVo(userInfo);
        if(!ObjectUtils.isEmpty(loginParameters.get("client_id"))){
            loginResult.setClientId(loginParameters.get("client_id"));
            loginResult.setClientSecret(loginParameters.get("client_secret"));
        }
        return ActionResult.success(loginResult);
    }

    @Override
    public int getOrder() {
        return ORDER;
    }


    @Override
    protected void preLogin(UserInfo userInfo, BaseSystemInfo baseSystemInfo) throws LoginException {

    }

    @Override
    protected void loginSuccess(UserInfo userInfo, BaseSystemInfo baseSystemInfo) {
        super.loginSuccess(userInfo, baseSystemInfo);

    }

    @Override
    protected DeviceType getDeviceType() {
        return DeviceType.TEMPUSER;
    }

    protected LoginVO getLoginVo(UserInfo userInfo){
        LoginVO loginVO = new LoginVO();
        loginVO.setTheme(userInfo.getTheme());
        loginVO.setToken(userInfo.getToken());
        return loginVO;
    }

    @Override
    public ActionResult logout() {
        //非临时用户不注销
        UserInfo userInfo = UserProvider.getUser();
        if(DeviceType.TEMPUSER.getDevice().equals(userInfo.getLoginDevice())){
            UserProvider.logoutByToken(userInfo.getToken());
        }
        return ActionResult.success("注销成功");
    }

    @Override
    protected String getGrantType() {
        return GRANT_TYPE;
    }

    @Override
    protected String getUserDetailKey() {
        return UserDetailsByUserAccountServiceImpl.USER_TYPE;
//        return UserDetailsByUserIdServiceImpl.USER_TYPE;
    }
}
