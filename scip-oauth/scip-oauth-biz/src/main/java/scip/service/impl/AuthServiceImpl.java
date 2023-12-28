package scip.service.impl;

import scip.base.ActionResult;
import scip.exception.LoginException;
import scip.granter.TokenGranter;
import scip.granter.TokenGranterBuilder;
import scip.model.LoginVO;
import scip.service.AuthService;
import scip.util.TenantProvider;
import scip.util.UserProvider;
import scip.utils.LoginHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 登录与退出服务 其他服务调用
 */
@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private TokenGranterBuilder tokenGranterBuilder;

    /**
     * 登录
     * @param parameters {grant_type}
     * @return
     * @throws LoginException
     */
    public ActionResult<LoginVO> login(Map<String, String> parameters) throws LoginException{
        TokenGranter tokenGranter = tokenGranterBuilder.getGranter(parameters.getOrDefault("grant_type", ""));
        ActionResult<LoginVO> result;
        try {
            result = tokenGranter.granter(parameters);
        }catch (Exception e){
            if(!(e instanceof LoginException)){
                String msg = e.getMessage();
                if(msg == null){
                    msg = "登录异常";
                }
                throw new LoginException(msg);
            }
            throw e;
        }finally{
            LoginHolder.clearUserEntity();
            TenantProvider.clearBaseSystemIfo();
        }
        return result;
    }


    /**
     * 踢出用户, 用户将收到Websocket下线通知
     * 执行流程：认证服务退出用户->用户踢出监听->消息服务发送Websocket推送退出消息
     * @param tokens
     */
    public ActionResult kickoutByToken(String... tokens){
        UserProvider.kickoutByToken(tokens);
        return ActionResult.success();
    }

    /**
     * 踢出用户, 用户将收到Websocket下线通知
     * 执行流程：认证服务退出用户->用户踢出监听->消息服务发送Websocket推送退出消息
     * @param userId
     * @param tenantId
     */
    public ActionResult kickoutByUserId(String userId, String tenantId){
        UserProvider.kickoutByUserId(userId, tenantId);
        return ActionResult.success();
    }
}
