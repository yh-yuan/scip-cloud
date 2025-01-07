package scip.granter;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import scip.base.ActionResult;
import scip.base.SynThirdInfoApi;
import scip.base.UserInfo;
import scip.base.entity.SynThirdInfoEntity;
import scip.base.entity.SysConfigEntity;
import scip.base.service.SynThirdInfoService;
import scip.base.service.SysconfigService;
import scip.consts.DeviceType;
import scip.exception.LoginException;
import scip.model.BaseSystemInfo;
import scip.model.LoginVO;
import scip.permission.UserApi;
import scip.permission.entity.TenantInfoEntity;
import scip.permission.entity.UserEntity;
import scip.permission.mapper.TenantInfoMapper;
import scip.permission.service.UserService;
import scip.service.impl.UserDetailsByUserAccountServiceImpl;
import scip.util.UserProvider;
import scip.utils.LoginHolder;
import scip.utils.PooledHttpClientUtils;

import javax.annotation.Resource;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Slf4j
@Component("paralogin")
@Service
public class ParaTokenGranter extends AbstractTokenGranter {
    private static final String GRANT_TYPE = "paralogin";

    public static final Integer ORDER = 3;
    private static final String URL_LOGIN = "";


    public ParaTokenGranter() {
        super(URL_LOGIN);
    }

    @Override
    protected String getUserDetailKey() {
        return UserDetailsByUserAccountServiceImpl.USER_TYPE;
    }

    @Override
    protected String getGrantType() {
        return GRANT_TYPE;
    }

    @Override
    public int getOrder() {
        return ORDER;
    }

    @Resource
    private SysconfigService sysconfigService;

    @Resource
    private UserDetailsServiceBuilder userDetailsServiceBuilder;

    @Resource
    private SynThirdInfoService synThirdInfoService;

    @Resource
    private UserService userService;
    @Resource
    private UserApi userApi;
    @Resource
    private SynThirdInfoApi synThirdInfoApi;
    @Resource
    private TenantInfoMapper tenantInfoMapper;

    @Override
    public ActionResult granter(Map<String, String> loginParameters) throws LoginException {
        // 获取系统配置
        List<SysConfigEntity> sysConfig = sysconfigService.getList("SysConfig");
        Map<String, String> sysConfigMap = new HashMap<>();
        sysConfig.forEach(v -> sysConfigMap.put(v.getFkey(), v.getValue()));

        String prefix_url = sysConfigMap.getOrDefault("para_prefix_url", "");
        String accessToken_url = sysConfigMap.getOrDefault("para_accessToken_url", "");
        String profile_url = sysConfigMap.getOrDefault("para_profile_url", "");
        String client_id = sysConfigMap.getOrDefault("para_client_id", "");
        String client_secret = sysConfigMap.getOrDefault("para_client_secret", "");
        String redirect_uri = URLEncoder.encode(sysConfigMap.getOrDefault("para_redirect_uri", ""));
        String grant_type = sysConfigMap.getOrDefault("para_grant_type", "");
        // 获取返回的code和target_uri
        String code = loginParameters.get("code");
        String target_uri = loginParameters.get("target_uri");

        // 解析code获取accessToken
        accessToken_url = prefix_url + accessToken_url +
                "?client_id=" + client_id +
                "&client_secret=" + client_secret +
                "&redirect_uri=" + redirect_uri +
                "&code=" + code +
                "&grant_type=" + grant_type;
        String tokenStr = PooledHttpClientUtils.doGet(accessToken_url, null);

        if (StringUtils.isNotBlank(tokenStr)) {
            // 解析accessToken获取user
            if (tokenStr.contains("&expires")) {
                int strStartIndex = tokenStr.indexOf("access_token=");
                int strEndIndex = tokenStr.indexOf("&expires");
                tokenStr = tokenStr.substring(strStartIndex, strEndIndex);
            }
            String accessToken = tokenStr.substring("access_token=".length());
            profile_url = prefix_url + profile_url + "?access_token=" + accessToken;
            String userStr = PooledHttpClientUtils.doGet(profile_url, new HashMap<>());
            // 根据user获取应用系统token
            if (StringUtils.isNotBlank(userStr)) {
                JSONObject userJson = JSONObject.parseObject(userStr);
                String id = userJson.getString("id");
                if (StringUtils.isNotBlank(id)) {
//                    SynThirdInfoEntity synThirdInfoEntity = synThirdInfoService.getInfoByThirdObjId("3", "2", id);
                    SynThirdInfoEntity synThirdInfoEntity = synThirdInfoApi.getInfoByThirdObjIdByTenant("3", "2", id, configValueUtil.getTenantId());

                    if (synThirdInfoEntity != null) {
                        String sysObjId = synThirdInfoEntity.getSysObjId();
//                        UserEntity userEntity = userService.getInfoForTenantId(sysObjId, configValueUtil.getTenantId());
                        UserEntity userEntity=userApi.getInfoByTenantId(sysObjId, configValueUtil.getTenantId());
                        if (userEntity != null) {
                            // 生成token
                            UserInfo userInfo = new UserInfo();
                            String loginName = userEntity.getAccount();
                            userInfo.setUserAccount(userEntity.getAccount());
                            //切换租户
                            switchTenant(userInfo);
                            if (!ObjectUtils.isEmpty(userInfo) && !ObjectUtils.isEmpty(userInfo.getTenantId())) {
                                TenantInfoEntity tenantInfo = tenantInfoMapper.selectById(userInfo.getTenantId());
                                if (!ObjectUtils.isEmpty(tenantInfo)) {
                                    userInfo.setTenantName(tenantInfo.getFFullName());
                                    userInfo.setTenantCode(tenantInfo.getFEnCode());
                                }
                            }

                            BaseSystemInfo baseSystemInfo = new BaseSystemInfo();
                            if (loginName.contains("@")) {
                                //获取系统配置
                                baseSystemInfo = getSysconfig(userInfo);
                            } else {
                                baseSystemInfo = getSysconfig();
                            }
                            //登录账号
                            super.loginAccount(userInfo, baseSystemInfo);
                            //返回登录信息
                            LoginVO loginResult = getLoginVo(userInfo);
                            if (!ObjectUtils.isEmpty(loginParameters.get("client_id"))) {
                                loginResult.setClientId(loginParameters.get("client_id"));
                                loginResult.setClientSecret(loginParameters.get("client_secret"));
                            }
                            //设置token
                            redisUtil.insert(userInfo.getId(), loginResult, userInfo.getTokenTimeout() * 60);
                            loginResult.setTargetUri(target_uri);
                            return ActionResult.success(loginResult);
                        }
                    }
                }
            }
        }
        return null;
    }

    protected void preAuthenticate(UserInfo userInfo) throws LoginException {
        //验证密码
        UserEntity userEntity = userDetailsServiceBuilder.getUserDetailService(UserDetailsByUserAccountServiceImpl.USER_TYPE).loadUserEntity(userInfo);
        //取消密码验证
        LoginHolder.setUserEntity(userEntity);
    }

    protected LoginVO getLoginVo(UserInfo userInfo) {
        LoginVO loginVO = new LoginVO();
        loginVO.setTheme(userInfo.getTheme());
        loginVO.setToken(userInfo.getToken());
        return loginVO;
    }

    @Override
    protected void loginSuccess(UserInfo userInfo, BaseSystemInfo baseSystemInfo) {
        super.loginSuccess(userInfo, baseSystemInfo);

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
        return ActionResult.success("注销成功");
    }
}
