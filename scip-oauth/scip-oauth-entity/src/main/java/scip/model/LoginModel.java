package scip.model;

import lombok.Data;

import java.io.Serializable;

/**
 * 登陆判断是否需要验证码
 *
 * @author scip开发平台组
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class LoginModel implements Serializable {

    /**
     * 是否开启验证码
     */
    private Integer enableVerificationCode;

    /**
     * 验证码位数
     */
    private Integer verificationCodeNumber;

    /**
     * 登陆图标
     * @return
     */
    private String loginIcon;

    public Integer getEnableVerificationCode() {
        return enableVerificationCode;
    }

    public void setEnableVerificationCode(Integer enableVerificationCode) {
        this.enableVerificationCode = enableVerificationCode;
    }

    public Integer getVerificationCodeNumber() {
        return verificationCodeNumber;
    }

    public void setVerificationCodeNumber(Integer verificationCodeNumber) {
        this.verificationCodeNumber = verificationCodeNumber;
    }


}
