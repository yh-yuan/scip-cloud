package scip.controller;

import cn.dev33.satoken.context.SaHolder;
import cn.dev33.satoken.context.model.SaCookie;
import cn.dev33.satoken.context.model.SaResponse;
import cn.dev33.satoken.session.SaSession;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.StrPool;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import scip.base.ActionResult;
import scip.base.SysConfigApi;
import scip.base.UserInfo;
import scip.base.entity.SysConfigEntity;
import scip.base.service.SysconfigService;
import scip.config.ConfigValueUtil;
import scip.config.ScipOauthConfig;
import scip.consts.LoginTicketStatus;
import scip.entity.WxMsg;
import scip.exception.LoginException;
import scip.granter.TokenGranterBuilder;
import scip.model.*;
import scip.model.login.PcUserVO;
import scip.oauth.AuthApi;
import scip.permission.SocialsUserApi;
import scip.permission.UserApi;
import scip.permission.entity.UserEntity;
import scip.permission.entity.WxUserEntity;
import scip.permission.model.socails.SocialsUserVo;
import scip.service.AuthService;
import scip.service.LoginService;
import scip.util.*;
import scip.util.data.DataSourceContextHolder;
import scip.utils.JwtUtil;
import scip.wx.WxService;

import javax.servlet.http.HttpServletRequest;
import java.net.URLEncoder;
import java.util.*;

import static scip.consts.AuthConsts.PARAMS_scip_TICKET;

/**
 * 登录控制器
 *
 * @author scip开发平台组
 * @version V1.0.0
 * @copyright scip
 *
 */
@Slf4j
@RestController
@Api(tags = "登陆数据", value = "Login")
public class LoginController implements AuthApi {

    @Autowired
    private UserApi userApi;
    @Autowired
    private WxService wxService;
    @Autowired
    private LoginService loginService;
    @Autowired
    private AuthService authService;
    @Autowired
    private UserProvider userProvider;
    @Autowired
    private ConfigValueUtil configValueUtil;
    @Autowired
    private ScipOauthConfig oauthConfig;
    @Autowired
    private SysConfigApi sysConfigApi;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private TokenGranterBuilder tokenGranterBuilder;
    @Autowired
    private SocialsUserApi socialsUserApi;
    @Autowired
    private SysconfigService sysconfigService;

    @Override
    @ApiOperation("登陆")
    @RequestMapping(value = "/Login/**", method = {RequestMethod.GET, RequestMethod.POST})
    public ActionResult<LoginVO> login(@RequestParam Map<String, String> parameters) throws LoginException {
        return authService.login(parameters);
    }

    /**
     * 重定向
     * @param parameters
     * @throws LoginException
     */
    @GetMapping("/paraLogin")
    public void paraLoginRedirect(@RequestParam Map<String, String> parameters) throws LoginException {
        String target_uri = parameters.get("target_uri");
        if (target_uri == null) {
            return;
        }
        target_uri = URLEncoder.encode(target_uri);

        List<SysConfigEntity> sysConfig = sysconfigService.getList("SysConfig");
        Map<String, String> sysConfigMap = new HashMap<>();
        sysConfig.forEach(v -> sysConfigMap.put(v.getFkey(), v.getValue()));

        String prefix_url = sysConfigMap.getOrDefault("para_prefix_url", "");
        String authorize_url = sysConfigMap.getOrDefault("para_authorize_url", "");
        String client_id = sysConfigMap.getOrDefault("para_client_id", "");
        String redirect_uri = URLEncoder.encode(sysConfigMap.getOrDefault("para_redirect_uri", ""));
        String response_type = sysConfigMap.getOrDefault("para_response_type", "");
        long oauth_timestamp = new Date().getTime();

        SaResponse saResponse = SaHolder.getResponse();
        saResponse.redirect(prefix_url + authorize_url +
                "?client_id=" + client_id +
                "&response_type=" + response_type +
                "&redirect_uri=" + redirect_uri +
                "&target_uri=" + target_uri +
                "&oauth_timestamp=" + oauth_timestamp);
    }

    /**
     * 单点登录回调接口
     */
    @GetMapping("/autoLogin")
    public ActionResult<LoginVO> paraLoginCallback(@RequestParam Map<String, String> parameters) throws LoginException {
        String target_uri = parameters.get("target_uri");
        if (target_uri == null) {
            throw new LoginException("缺少请求参数：target_uri");
        }
        String code = parameters.get("code");
        if(code == null){
            Map<String, String> parametersTemp = new HashMap<>();
            parametersTemp.put("target_uri", target_uri);
            paraLoginRedirect(parametersTemp);
            throw new LoginException("缺少请求参数：code");
        }
        HashMap<String,String> loginParam = new HashMap<>();
        loginParam.put("grant_type","paralogin");
        loginParam.put("code",code);
        loginParam.put("target_uri", target_uri);
        ActionResult<LoginVO> loginVOActionResult;

        try {
            loginVOActionResult = authService.login(loginParam);
            loginVOActionResult.setMessage(target_uri);
            log.info(JsonUtil.getObjectToString( loginVOActionResult));
        } catch (Exception e) {
            log.error(e.getMessage());
            throw new LoginException("para登录生成token失败");
        }

        return loginVOActionResult;
    }


    @RequestMapping(value = "/Login/singleLogin", method = {RequestMethod.GET, RequestMethod.POST})
    public ActionResult<LoginVO> singleLogin(@RequestParam Map<String, String> parameters) throws LoginException {

        String userId = parameters.get("userId");
        HashMap<String,String> loginParam = new HashMap<>();
        loginParam.put("grant_type","single");
        loginParam.put("userId",userId);
//        loginParam.put("account",userEntity.getAccount());
//        loginParam.put("client_id",userEntity.getAccount());
        loginParam.put("client_secret","123456");
        loginParam.put("scope","all");

        ActionResult<LoginVO> loginVOActionResult;
        try {
            loginVOActionResult = authService.login(loginParam);
        } catch (Exception e) {
            log.error(e.getMessage());
            throw new LoginException(e.getMessage());
        }
        return loginVOActionResult;
    }

    /**
     * 验证密码
     *
     * @return
     */
    @ApiOperation("锁屏解锁登录")
    @PostMapping("/LockScreen")
    public ActionResult lockScreen(@RequestBody LoginForm loginForm) throws LoginException {
        UserEntity userEntity = userApi.getInfoByAccount(loginForm.getAccount());
        if (userEntity == null) {
            UserInfo userInfo = UserProvider.getUser();
            if (userInfo.getUserId() != null) {
                UserProvider.logoutByUserId(userInfo.getUserId());
            }
            throw new LoginException("账号不存在");
        }
        if (!Md5Util.getStringMd5(loginForm.getPassword().toLowerCase() + userEntity.getSecretkey().toLowerCase()).equals(userEntity.getPassword())) {
            throw new LoginException("账户或密码错误，请重新输入。");
        }
        return ActionResult.success("验证成功");
    }

    /**
     * 登录注销
     *
     * @return
     */
    @NoDataSourceBind
    @ApiOperation("退出")
    @RequestMapping(value = {"/Logout", "/Logout/{grandtype}"}, method = {RequestMethod.GET, RequestMethod.POST})
    public ActionResult logout(@PathVariable(value = "grandtype", required = false) String grandtype) {
        return tokenGranterBuilder.getGranterByLogin(grandtype).logout();
    }

    /**
     * 踢出指定用户, 推送Websocket用户被强制下线
     *
     * @param tokens
     */
    @Override
    @NoDataSourceBind
    @ApiOperation("踢出指定用户")
    @PostMapping(value = {"/KickoutToken"})
    public void kickoutByToken(@RequestParam(value = "tokens", required = false) String[] tokens, @RequestParam(name = "userId", required = false) String userId, @RequestParam(name = "tenantId", required = false) String tenantId) {
        if (StringUtil.isNotEmpty(tokens)) {
            authService.kickoutByToken(tokens);
        } else {
            authService.kickoutByUserId(userId, tenantId);
        }
    }

    /**
     * 获取用户登录信息
     *
     * @return
     */

    @ApiOperation("获取用户登录信息")
    @GetMapping("/CurrentUser")
    public ActionResult<PcUserVO> currentUser(String type) throws LoginException {
        if (StringUtil.isEmpty(type)) {
            type = "Web";
        } else {
            type = "App";
        }
        PcUserVO pcUserVO = loginService.getCurrentUser(type,"","");
        if (pcUserVO == null) {
            throw new LoginException("账户异常");
        }
        return ActionResult.success(pcUserVO);
    }
    /**
     * 获取用户登录信息
     *
     * @return
     */

    @Override
    @ApiOperation("获取用户登录信息")
    @PostMapping("/currentUserBySystem")
    public ActionResult<PcUserVO> currentUserBySystem(@RequestParam(name = "type", required = false) String type, @RequestParam(name = "appId", required = false) String appId, @RequestParam(name = "appSecret", required = false) String appSecret) throws LoginException {
        if (StringUtil.isEmpty(type)) {
            type = "Web";
        } else {
            type = "App";
        }
        PcUserVO pcUserVO = loginService.getCurrentUser(type,appId,appSecret);
        if (pcUserVO == null) {
            throw new LoginException("账户异常");
        }
        return ActionResult.success(pcUserVO);
    }
    /**
     * 图形验证码
     *
     * @return
     */
    @NoDataSourceBind()
    @ApiOperation("图形验证码")
    @GetMapping("/ImageCode/{codeLength}/{timestamp}")
    public void imageCode(@PathVariable("codeLength") Integer codeLength, @PathVariable("timestamp") String timestamp) {
        DownUtil.downCode(codeLength);
        redisUtil.insert(timestamp, ServletUtil.getSession().getAttribute(CodeUtil.RANDOMCODEKEY), 300);
    }

    /**
     * 注销用户
     *
     * @return
     */
    @ApiOperation("注销用户")
    @PostMapping("/logoutCurrentUser")
    public ActionResult logoutCurrentUser() {
        UserInfo userInfo = UserProvider.getUser();
        if (userInfo.getIsAdministrator() != null && UserProvider.getUser().getIsAdministrator()) {
            return ActionResult.fail("管理员不能注销");
        }
        if (userInfo.getIsAdministrator() != null) {
            if (!userInfo.getIsAdministrator()) {
                userApi.delete(userApi.getInfoById(userInfo.getUserId()));
                UserProvider.kickoutByUserId(userInfo.getUserId(), DataSourceContextHolder.getDatasourceId());
            }
        }
        return ActionResult.success("注销成功");
    }

    /**
     * 判断是否需要验证码
     *
     * @param account 账号
     */
    @NoDataSourceBind()
    @ApiOperation("判断是否需要验证码")
    @GetMapping("/getConfig/{account}")
    public ActionResult check(@PathVariable(value ="account",required = false) String account) throws LoginException {
        LoginModel loginModel = new LoginModel();
        String tenantId = "0";
        String tenantDbConnectionString = "0";
        boolean isAssignDataSource = false;
        if (configValueUtil.isMultiTenancy()) {
            LoginForm loginForm = new LoginForm();
            loginForm.setAccount(account);
            UserInfo userInfo = new UserInfo();
            userInfo.setUserAccount(loginForm.getAccount());
            userInfo = loginService.getTenantAccount(userInfo);
            tenantId = userInfo.getTenantId();
            if(tenantId.equals("admin")){
                tenantId = "";
            }
            tenantDbConnectionString = userInfo.getTenantDbConnectionString();
            isAssignDataSource = userInfo.isAssignDataSource();
        }
        // 获取配置
        BaseSystemInfo sysConfigInfo = sysConfigApi.getSysInfo(tenantId, tenantDbConnectionString, isAssignDataSource);
        //返回登陆图标
        if (Objects.nonNull(sysConfigInfo)){
            loginModel.setLoginIcon(sysConfigInfo.getLoginIcon());
        }
        // 是否开启验证码
        if (Objects.nonNull(sysConfigInfo) && "1".equals(String.valueOf(sysConfigInfo.getEnableVerificationCode()))) {
            loginModel.setEnableVerificationCode(1);
            Integer verificationCodeNumber = sysConfigInfo.getVerificationCodeNumber();
            loginModel.setVerificationCodeNumber(verificationCodeNumber == null ? 4 : verificationCodeNumber);
            return ActionResult.success(loginModel);
        }
        loginModel.setEnableVerificationCode(0);
        return ActionResult.success(loginModel);
    }

    /**
     * 根据平台类型判断是否需要验证码，增加平台类型和登陆图标
     */
    @NoDataSourceBind()
    @ApiOperation("判断是否需要验证码")
    @GetMapping("/getConfig")
    public ActionResult getConfig()  {
        LoginModel loginModel = new LoginModel();

        // 获取配置
        BaseSystemInfo sysConfigInfo = sysConfigApi.getSysConfigInfo();
        //返回登陆图标
        if (Objects.nonNull(sysConfigInfo)){
            loginModel.setLoginIcon(sysConfigInfo.getLoginIcon());
        }
        // 是否开启验证码
        if (Objects.nonNull(sysConfigInfo) && "1".equals(String.valueOf(sysConfigInfo.getEnableVerificationCode()))) {
            loginModel.setEnableVerificationCode(1);
            Integer verificationCodeNumber = sysConfigInfo.getVerificationCodeNumber();
            loginModel.setVerificationCodeNumber(verificationCodeNumber == null ? 4 : verificationCodeNumber);
            return ActionResult.success(loginModel);
        }
        loginModel.setEnableVerificationCode(0);
        return ActionResult.success(loginModel);
    }

    /**
     * 获取登录配置, 是否需要跳转、第三方登录信息
     *
     * @return {re}
     * @throws LoginException
     */
    @NoDataSourceBind()
    @ApiOperation("获取登录配置")
    @GetMapping("/getLoginConfig")
    public ActionResult<LoginConfigModel> getLoginConfig() {
        LoginConfigModel loginConfigModel = new LoginConfigModel();
        if(oauthConfig.getSsoEnabled()){
            String url = oauthConfig.getLoginPath() + StrPool.SLASH + oauthConfig.getDefaultSSO();
            loginConfigModel.setRedirect(true);
            loginConfigModel.setUrl(url);
            loginConfigModel.setTicketParams(PARAMS_scip_TICKET);
        } else {
            //追加第三方登录配置
            List<SocialsUserVo> loginList = socialsUserApi.getLoginList(PARAMS_scip_TICKET.toUpperCase());
            if (CollectionUtil.isNotEmpty(loginList)) {
                loginConfigModel.setSocialsList(loginList);
                loginConfigModel.setRedirect(false);
                loginConfigModel.setTicketParams(PARAMS_scip_TICKET);
            }
        }
        return ActionResult.success(loginConfigModel);
    }


    /**
     * 获取登录票据
     * @return {msg:有效期, data:票据}
     */
    @NoDataSourceBind()
    @ApiOperation("获取登录票据")
    @GetMapping("/getTicket")
    public ActionResult<String> getTicket() {
        LoginTicketModel ticketModel = new LoginTicketModel();
        ticketModel.setTicketTimeout(System.currentTimeMillis() + oauthConfig.getTicketTimeout()*1000);
        String ticket = TicketUtil.createTicket(ticketModel, oauthConfig.getTicketTimeout());
        return ActionResult.success(ticketModel.getTicketTimeout().toString(), ticket);
    }

    /**
     * 检测票据登录状态
     *
     * @return {re}
     * @throws LoginException
     */
    @NoDataSourceBind()
    @ApiOperation("获取登录状态")
    @GetMapping("/getTicketStatus/{ticket}")
    public ActionResult<LoginTicketModel> getTicketStatus(@PathVariable("ticket") String ticket) {
        LoginTicketModel ticketModel = TicketUtil.parseTicket(ticket);
        if (ticketModel == null) {
            ticketModel = new LoginTicketModel().setStatus(LoginTicketStatus.Invalid.getStatus()).setValue("票据失效！");
        } else {
            if (ticketModel.getStatus() != LoginTicketStatus.UnLogin.getStatus() &&ticketModel.getStatus() != LoginTicketStatus.UnBind.getStatus()) {
                TicketUtil.deleteTicket(ticket);
            }
        }
        return ActionResult.success(ticketModel);
    }

    @ApiOperation("订阅")
    @GetMapping("/wxSub")
    public JSONObject wxSub() {
        return wxService.getTemplateList();
    }

    @ApiOperation("发送")
    @PostMapping("/sendMsg")
    public JSONObject sendMsg(@RequestBody WxMsg wxMsg) {
        return wxService.sendMsg(wxMsg.getTouser(), wxMsg.getSubType(), wxMsg.getData());
    }

    @ApiOperation("微信解绑")
    @GetMapping("/deleteWxUser")
    public ActionResult deleteWxUserId(HttpServletRequest httpServletRequest, @RequestParam String openId) {
        String token = httpServletRequest.getHeader("Authorization");
        String userId = JwtUtil.getUserId(token);
        WxUserEntity wxUserEntity = new WxUserEntity();
        wxUserEntity.setFUserId(userId);
        wxUserEntity.setFWxId(openId);
        boolean isSuccess = userApi.deleteWxUserId(wxUserEntity);
        if(isSuccess) {
            return ActionResult.success("解绑成功");
        } else {
            return ActionResult.success("解绑失败");
        }
    }


    @ApiOperation("通过密钥获取token")
    @RequestMapping(value = "/Login/getTokenByKey", method = {RequestMethod.GET, RequestMethod.POST})
    public ActionResult getTokenByKey(@RequestParam String key) {
        // 解码
        String decodedString = DesUtil.base64Decode(key);
        if (!StringUtil.isEmpty(decodedString)){
            String[] parts = decodedString.split(":");
            String value =  String.valueOf(redisUtil.getString(parts[2]));
            if(StringUtil.isEmpty(value)) {
                return ActionResult.success(value);
            } else {
                return ActionResult.success(value);
            }
        }
        return ActionResult.success();
    }



    @ApiOperation("换取用户信息")
    @RequestMapping(value = "/Login/tokenParse", method = {RequestMethod.GET, RequestMethod.POST})
    public ActionResult<JwtVO> tokenParse(@RequestParam  String token)  {
        JwtVO userInfo = JwtUtil.getUserInfo(token);
        userInfo.setToken(token);
        return ActionResult.success(userInfo);
    }

    @ApiOperation("密钥交换token")
    @RequestMapping(value = "/exchangeTokenOnKey", method = {RequestMethod.POST})
    public ActionResult<JwtVO> exchangeTokenOnKey(@RequestBody String key) {
     try{
         // 解码
         String decodedString = DesUtil.base64Decode(key);
         if (!StringUtil.isEmpty(decodedString)) {
             String[] parts = decodedString.split(":");
             String value = String.valueOf(redisUtil.getString(parts[2]));
             if (!StringUtil.isEmpty(value)) {
                 cn.hutool.json.JSONObject jsonObject = new cn.hutool.json.JSONObject(value);
                 String token = jsonObject.getStr("token");
                 JwtVO userInfo = JwtUtil.getUserInfo(token);
                 userInfo.setToken(token);
                 return   ActionResult.success(userInfo);
             }
         }
     }catch (Exception e){
         log.error(key+"认证失败"+e.getMessage());
     }

        ActionResult jsonData = new ActionResult();
        jsonData.setMessage("Token验证失败");
        jsonData.setCode(602);
        jsonData.setSuccess(false);
        jsonData.setCodeDescription("");
        return jsonData;
    }
}
