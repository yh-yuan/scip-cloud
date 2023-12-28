package scip.service;

import scip.base.ActionResult;
import scip.exception.LoginException;
import scip.model.LoginVO;

import java.util.Map;

public interface AuthService {
    ActionResult<LoginVO> login(Map<String, String> parameters) throws LoginException;

    ActionResult kickoutByToken(String... tokens);

    ActionResult kickoutByUserId(String userId, String tenantId);
}
