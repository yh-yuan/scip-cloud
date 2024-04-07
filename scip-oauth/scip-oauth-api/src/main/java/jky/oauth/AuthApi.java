package scip.oauth;

import scip.base.ActionResult;
import scip.exception.LoginException;
import scip.model.LoginVO;
import scip.utils.FeignName;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

@FeignClient(name = FeignName.OAUTH_SERVER_NAME)
public interface AuthApi {

    /**
     * 只能使用登录临时用户{userId, tenantId}
     * @param parameters
     * @return
     * @throws LoginException
     */
    @RequestMapping(value = "/Login", method = {RequestMethod.POST})
    ActionResult<LoginVO> login(@RequestParam Map<String, String> parameters) throws LoginException;


    @PostMapping(value = {"/KickoutToken" })
    void kickoutByToken(@RequestParam(value = "tokens", required = false) String[] tokens, @RequestParam(name = "userId", required = false) String userId, @RequestParam(name = "tenantId", required = false) String tenantId);

      //todo /Logout   /CurrentUser
}
