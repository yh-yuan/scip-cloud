package scip.oauth.fallback;

import scip.base.ActionResult;
import scip.exception.LoginException;
import scip.model.LoginVO;
import scip.model.login.PcUserVO;
import scip.oauth.AuthApi;

import java.util.Map;

public class AuthApiFallback implements AuthApi {
    @Override
    public ActionResult<LoginVO> login(Map<String, String> parameters) throws LoginException {
        return ActionResult.fail("登录失败");
    }

    @Override
    public void kickoutByToken(String[] tokens, String userId, String tenantId) {

    }

    /**
     * 获取用户登录信息
     *
     * @param type
     * @return
     */
    @Override
    public ActionResult<PcUserVO> currentUser(String type) throws LoginException {
        return ActionResult.fail("获取失败");
    }

}
