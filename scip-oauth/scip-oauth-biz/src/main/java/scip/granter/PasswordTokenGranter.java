package scip.granter;

import cn.dev33.satoken.context.SaHolder;
import cn.dev33.satoken.stp.StpUtil;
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
@Component(GRANT_TYPE)
public class PasswordTokenGranter extends AbstractTokenGranter {

    public static final String GRANT_TYPE = "password";
    public static final Integer ORDER = 1;
    private static final String URL_LOGIN = "";


    public PasswordTokenGranter() {
        super(URL_LOGIN);
    }

    @Autowired
    private UserApi userApi;

    @Autowired
    private UserDetailsServiceBuilder userDetailsServiceBuilder;

    @Autowired
    private SocialsUserApi socialsUserApi;

    @Autowired
    private UserDeviceApi userDeviceApi;

    @Autowired
    private TenantInfoMapper tenantInfoMapper;


    @Override
    public ActionResult granter(Map<String, String> loginParameters) throws LoginException {
//        LoginForm loginForm = JsonUtil.getJsonToBean(loginParameters, LoginForm.class);
//        UserInfo userInfo = new UserInfo();
//        userInfo.setUserAccount(loginForm.getAccount());
//
//        //获取系统配置
//        BaseSystemInfo baseSystemInfo = getSysconfig();
//        //预检信息
//        preAuthenticate(loginForm, userInfo, baseSystemInfo);
//
//        Integer tokenTimeOut = Integer.valueOf(baseSystemInfo.getTokenTimeout());
//        userInfo.setTokenTimeout(tokenTimeOut);
//        userInfo.setOverdueTime(DateUtil.dateAddMinutes(null, tokenTimeOut));
//
//        //登录账号
//        super.loginAccount(userInfo, baseSystemInfo);
//
//
////        //切换租户
//   //   switchTenant(userInfo);
//        //获取系统配置
//      //  BaseSystemInfo baseSystemInfo = getSysconfig(userInfo);
//        //预检信息
//       // preAuthenticate(loginForm, userInfo, baseSystemInfo);
//
//        //返回登录信息
//        LoginVO loginResult = getLoginVo(userInfo);
//        return ActionResult.success(loginResult);


        LoginForm loginForm = JsonUtil.getJsonToBean(loginParameters, LoginForm.class);
        UserInfo userInfo = new UserInfo();
        String loginName=loginForm.getAccount();
        userInfo.setUserAccount(loginForm.getAccount());
        //切换租户
        switchTenant(userInfo);
        if(!ObjectUtils.isEmpty(userInfo) && !ObjectUtils.isEmpty(userInfo.getTenantId())){
            TenantInfoEntity tenantInfo = tenantInfoMapper.selectById(userInfo.getTenantId());
            if(!ObjectUtils.isEmpty(tenantInfo)){
                userInfo.setTenantName(tenantInfo.getFFullName());
                userInfo.setTenantCode(tenantInfo.getFEnCode());
            }
        }

        BaseSystemInfo baseSystemInfo=new BaseSystemInfo();
        if(loginName.contains("@")) {
            //获取系统配置
            baseSystemInfo = getSysconfig(userInfo);
        }else{
            baseSystemInfo = getSysconfig();
        }
        //预检信息
        preAuthenticate(loginForm, userInfo, baseSystemInfo);
        //登录账号
        super.loginAccount(userInfo, baseSystemInfo);
        //返回登录信息
        LoginVO loginResult = getLoginVo(userInfo);
        if(!ObjectUtils.isEmpty(loginParameters.get("client_id"))){
            loginResult.setClientId(loginParameters.get("client_id"));
            loginResult.setClientSecret(loginParameters.get("client_secret"));
        }
        //设置token
        setTokenByUser(loginResult,userInfo);
        return ActionResult.success(loginResult);
    }

    public void setTokenByUser(LoginVO loginResult,UserInfo userInfo){
        redisUtil.insert(userInfo.getId(), loginResult, userInfo.getTokenTimeout()*60);
    }





    @Override
    public int getOrder() {
        return ORDER;
    }

    /**
     * 可重写实现邮箱、短信、TOTP验证
     *
     * @param loginForm
     * @param sysConfigInfo
     * @throws LoginException
     */
    protected void preAuthenticate(LoginForm loginForm, UserInfo userInfo, BaseSystemInfo sysConfigInfo) throws LoginException {
        // 判断是否开启验证码
        if (Objects.nonNull(sysConfigInfo) && "1".equals(String.valueOf(sysConfigInfo.getEnableVerificationCode()))) {
            // 验证验证码
            String timestamp = String.valueOf(redisUtil.getString(loginForm.getTimestamp()));
            if (StringUtil.isEmpty(timestamp) || !loginForm.getCode().equalsIgnoreCase(timestamp)) {
                throw new LoginException(MsgCode.LOG104.get());
            }
        }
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

    protected void authenticate(LoginForm loginForm, UserEntity userEntity) throws LoginException {
        String inputPwd = loginForm.getPassword();
        if (!userEntity.getPassword().equals(Md5Util.getStringMd5(inputPwd + userEntity.getSecretkey().toLowerCase()))) {
            throw new LoginException(MsgCode.LOG101.get());
        }
    }

    protected void authenticateFailure(UserEntity entity, BaseSystemInfo sysConfigInfo) {
        if (entity != null) {
            // 超级管理员特权，不会锁定
            if (!"admin".equals(entity.getAccount())) {
                // 判断是否需要锁定账号，哪种锁定方式
                // 大于2则判断有效
                Integer errorsNumber = sysConfigInfo.getPasswordErrorsNumber();
                // 判断是否开启
                if (errorsNumber != null && errorsNumber > 2) {
                    // 加入错误次数
                    Integer errorCount = entity.getLogErrorCount() != null ? entity.getLogErrorCount() + 1 : 1;
                    entity.setLogErrorCount(errorCount);
                    Integer lockType = sysConfigInfo.getLockType();
                    if (errorCount >= errorsNumber) {
                        entity.setEnabledMark(2);
                        // 如果是延时锁定
                        if (Objects.nonNull(lockType) && lockType == 2) {
                            Integer lockTime = sysConfigInfo.getLockTime();
                            Date date = new Date((System.currentTimeMillis() + (lockTime * 60 * 1000)));
                            entity.setUnlockTime(date);
                        }
                    }
                    if (lockType == 1) {
                        entity.setUnlockTime(null);
                    }
                    userApi.updateById(new UserUpdateModel(entity, DataSourceContextHolder.getDatasourceId(), DataSourceContextHolder.getDatasourceName(), DataSourceContextHolder.isAssignDataSource()));
                }
            }
        }
    }

    @Override
    protected void preLogin(UserInfo userInfo, BaseSystemInfo baseSystemInfo) throws LoginException {

    }

    @Override
    protected void loginSuccess(UserInfo userInfo, BaseSystemInfo baseSystemInfo) {
        super.loginSuccess(userInfo, baseSystemInfo);
        //登录成功绑定第三方
        if (SaHolder.getRequest().hasParam(AuthConsts.PARAMS_scip_TICKET)) {
            String ticket = SaHolder.getRequest().getParam(AuthConsts.PARAMS_scip_TICKET);
            LoginTicketModel ticketModel = TicketUtil.parseTicket(ticket);
            if (ticketModel != null) {
                SocialUnbindModel jsonToBean = JsonUtil.getJsonToBean(ticketModel.getValue(), SocialUnbindModel.class);
                if (jsonToBean != null) {
                    socialsUserApi.loginAutoBinding(jsonToBean.getSocialType(), jsonToBean.getSocialUnionid(), jsonToBean.getSocialName(),
                            userInfo.getUserId(), userInfo.getTenantId());
                }
            }
        }
        if (SaHolder.getRequest().hasParam(AuthConsts.Client_Id)) {
            String Client_Id = SaHolder.getRequest().getParam(AuthConsts.Client_Id);
            if(StringUtil.isNotBlank(Client_Id) && !"null".equals(Client_Id) && !"undefined".equals(Client_Id)) {
                UserDeviceEntity userDeviceEntity = userDeviceApi.getInfoByClientId(Client_Id);
                if (userDeviceEntity != null) {
                    userDeviceEntity.setUserId(userInfo.getUserId());
                    userDeviceEntity.setLastModifyTime(DateUtil.getNowDate());
                    userDeviceEntity.setLastModifyUserId(userInfo.getUserId());
                    userDeviceApi.update(userDeviceEntity.getId(), userDeviceEntity);
                } else {
                    userDeviceEntity = new UserDeviceEntity();
                    userDeviceEntity.setId(RandomUtil.uuId());
                    userDeviceEntity.setUserId(userInfo.getUserId());
                    userDeviceEntity.setClientId(Client_Id);
                    userDeviceEntity.setCreatorTime(DateUtil.getNowDate());
                    userDeviceEntity.setCreatorUserId(userInfo.getUserId());
                    userDeviceApi.create(userDeviceEntity);
                }
            }
        }
    }

    protected LoginVO getLoginVo(UserInfo userInfo) {
        LoginVO loginVO = new LoginVO();
        loginVO.setTheme(userInfo.getTheme());
        loginVO.setToken(userInfo.getToken());
        return loginVO;
    }

    @Override
    public ActionResult logout() {
        UserInfo userInfo = UserProvider.getUser();
        if (userInfo.getUserId() != null) {
            if ("1".equals(String.valueOf(loginService.getBaseSystemConfig(userInfo.getTenantId(), userInfo.getTenantDbConnectionString(), userInfo.isAssignDataSource()).getSingleLogin()))) {
                UserProvider.logoutByUserId(userInfo.getUserId(), DeviceType.valueOf(userInfo.getLoginDevice()));
            } else {
                UserProvider.logoutByToken(userInfo.getToken());
            }
        }
        StpUtil.logout();
        return ActionResult.success("注销成功");
    }

    @Override
    protected String getGrantType() {
        return GRANT_TYPE;
    }

    @Override
    protected String getUserDetailKey() {
        return UserDetailsByUserAccountServiceImpl.USER_TYPE;
    }
}
