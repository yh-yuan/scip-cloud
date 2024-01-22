
package scip.provider.impl;

import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboService;
import scip.model.JwtVO;
import scip.provider.oauth.OauthProvider;
import scip.utils.JwtUtil;

/**
 * Dubbo服务提供者
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Slf4j
@DubboService
public class JwtProviderImpl implements OauthProvider {

    @Override
    public JwtVO tokenParse(String token) {
        return JwtUtil.getUserInfo(token);
    }
}
