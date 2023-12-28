package scip.oauth.fallback;

import scip.base.ActionResult;
import scip.exception.LoginException;
import scip.model.LoginVO;
import scip.oauth.AuthApi;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

public class AuthApiFallback implements AuthApi {
    @Override
    public ActionResult<LoginVO> login(Map<String, String> parameters) throws LoginException {
        return ActionResult.fail("登录失败");
    }

    @Override
    public void kickoutByToken(String[] tokens, String userId, String tenantId) {

    }

}
