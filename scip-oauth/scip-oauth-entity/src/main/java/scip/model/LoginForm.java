package scip.model;

import lombok.Data;

/**
 *
 * @author scip开发平台组
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class LoginForm {
    private String account;
    private String password;

    /**
     * 登录类型
     */
    private String grantType;
    /**
     * 验证码标识
     */
    private String timestamp;
    /**
     * 验证码
     */
    private String code;

    /**
     * 微信临时登录凭证code
     */
    private String js_code;

    public LoginForm() {
    }

    public LoginForm(String account, String password) {
        this.account = account;
        this.password = password;
    }
}
