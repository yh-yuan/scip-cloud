package scip.granter;

import scip.base.ActionResult;
import scip.base.UserInfo;
import scip.entity.WxToken;
import scip.exception.LoginException;
import scip.model.BaseSystemInfo;
import scip.model.LoginForm;
import scip.model.LoginVO;
import scip.permission.UserApi;
import scip.permission.entity.UserEntity;
import scip.permission.entity.WxUserEntity;
import scip.service.impl.UserDetailsByUserAccountServiceImpl;
import scip.util.JsonUtil;
import scip.util.Md5Util;
import scip.wx.WxService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

import static scip.granter.WeChatTokenGranter.GRANT_TYPE;

@Slf4j
@Component(GRANT_TYPE)
public class WeChatTokenGranter extends AbstractTokenGranter  {

    public static final String GRANT_TYPE = "wechat";


    public static final Integer ORDER = 2;

    private static final String URL_LOGIN = "";

    @Autowired
    private WxService wxService;

    @Autowired
    private UserApi usersApi;

    @Autowired
    private UserDetailsServiceBuilder userDetailsServiceBuilder;

    public WeChatTokenGranter () {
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
    public ActionResult granter(Map<String, String> loginParameters) throws LoginException {
        LoginForm loginForm = JsonUtil.getJsonToBean(loginParameters, LoginForm.class);

        if(loginForm.getJs_code() == null || loginForm.getJs_code().equals("")) {
            throw new LoginException("Js_code不存在！");
        }
        LoginVO loginVO = new LoginVO();
        WxToken wxToken = wxService.getWxToken(loginForm.getJs_code());
        String wxId = wxToken.getOpenid();
        if(wxId == null) {
            return ActionResult.fail(wxToken.getErrmsg());
        }

        UserEntity userEntity = null;
        UserInfo userInfo = new UserInfo();
        UserEntity userEntityForWx = usersApi.wxAutoLogin(wxId);
        if (userEntityForWx != null) {
            if (loginForm.getAccount() == null) {
                loginForm.setAccount(userEntityForWx.getAccount());
            }
            userInfo.setUserAccount(loginForm.getAccount());
            switchTenant(userInfo);
            BaseSystemInfo baseSystemInfo = getSysconfig(userInfo);
            userEntity = userDetailsServiceBuilder.getUserDetailService(UserDetailsByUserAccountServiceImpl.USER_TYPE).loadUserEntity(userInfo);
            if (!userEntityForWx.getId().equals(userEntity.getId())) {
                return ActionResult.fail("该账号已被其他微信账号绑定");
            }
            return getLoginVO(userInfo, baseSystemInfo, wxToken);
        } else {
            if (loginForm.getAccount() == null || loginForm.getPassword() == null) {
                return ActionResult.fail("该账号未绑定,需要账户密码并绑定");
            }
            userInfo.setUserAccount(loginForm.getAccount());
            switchTenant(userInfo);
            BaseSystemInfo baseSystemInfo = getSysconfig(userInfo);
            userEntity = userDetailsServiceBuilder.getUserDetailService(UserDetailsByUserAccountServiceImpl.USER_TYPE).loadUserEntity(userInfo);
            if (!userEntity.getPassword().equals(Md5Util.getStringMd5(loginForm.getPassword() + userEntity.getSecretkey().toLowerCase()))) {
                return ActionResult.fail("账号或密码错误");
            }
            WxUserEntity wxUserEntity = new WxUserEntity();
            wxUserEntity.setFUserId(userEntity.getId());
            wxUserEntity.setFWxId(wxToken.getOpenid());
            Boolean insertSuccess = usersApi.insertWxUserId(wxUserEntity);
            if(!insertSuccess) {
                return ActionResult.fail("该账号已被其他微信账号绑定");
            }
            return getLoginVO(userInfo, baseSystemInfo, wxToken);
        }
    }

    private ActionResult getLoginVO(UserInfo userInfo, BaseSystemInfo baseSystemInfo, WxToken wxToken) throws LoginException {
        super.loginAccount(userInfo, baseSystemInfo);
        //返回登录信息
        LoginVO loginResult = getLoginVo(userInfo);
        loginResult.setWxToken(wxToken);
        return ActionResult.success(loginResult);
    }

    protected LoginVO getLoginVo(UserInfo userInfo) {
        LoginVO loginVO = new LoginVO();
        loginVO.setTheme(userInfo.getTheme());
        loginVO.setToken(userInfo.getToken());
        return loginVO;
    }

    @Override
    public int getOrder() {
        return ORDER;
    }

}
