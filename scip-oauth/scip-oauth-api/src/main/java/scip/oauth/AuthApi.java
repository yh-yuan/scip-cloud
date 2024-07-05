package scip.oauth;

import io.swagger.annotations.ApiOperation;
import scip.base.ActionResult;
import scip.exception.LoginException;
import scip.model.JwtVO;
import scip.model.LoginVO;
import scip.model.login.PcUserVO;
import scip.utils.FeignName;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@FeignClient(name = FeignName.OAUTH_SERVER_NAME)
public interface AuthApi {

    /**
     * 登录
     * @param parameters
     * @return  用户信息
     * @throws LoginException
     */
    @RequestMapping(value = "/Login", method = {RequestMethod.POST})
    ActionResult<LoginVO> login(@RequestParam Map<String, String> parameters) throws LoginException;

    /**
     * 退出登录
     * @param tokens 令牌数组
     * @param userId 用户id
     * @param tenantId 租户id
     */
    @PostMapping(value = {"/KickoutToken" })
    void kickoutByToken(@RequestParam(value = "tokens", required = false) String[] tokens, @RequestParam(name = "userId", required = false) String userId, @RequestParam(name = "tenantId", required = false) String tenantId);


    /**
     * 获取用户登录信息
     *
     * @return
     */
    @ApiOperation("获取用户登录信息")
    @PostMapping(value = "/currentUserBySystem")
     ActionResult<PcUserVO> currentUserBySystem(@RequestParam(name = "type", required = false) String type, @RequestParam(name = "appId", required = false) String appId, @RequestParam(name = "appSecret", required = false) String appSecret) throws LoginException;

    /**
     * 换取token
     *
     * @return
     */
    @ApiOperation("换取token")
    @PostMapping(value = "/getTokenByKey")
    ActionResult getTokenByKey(String key) throws LoginException;

    /**
     * 换取token
     *
     * @return
     */
    @ApiOperation("根据密匙换取token")
    @RequestMapping(value = "/exchangeTokenOnKey", method = {RequestMethod.POST})
    ActionResult exchangeTokenOnKey(String key) throws LoginException;


}
