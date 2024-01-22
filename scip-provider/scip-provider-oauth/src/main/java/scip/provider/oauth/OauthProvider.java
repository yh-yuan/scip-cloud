package scip.provider.oauth;

import scip.model.JwtVO;

/**
 * 使用RPC获取token数据
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
public interface OauthProvider {

    JwtVO  tokenParse(String token);
}
