package scip.permission.util.socials;

import lombok.Data;
import me.zhyd.oauth.model.AuthCallback;

/**
 * 流程设计
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class AuthCallbackNew extends AuthCallback {
    private String authCode;
}
