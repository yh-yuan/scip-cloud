package scip.message.model;

import lombok.Data;

import java.util.List;

/**
 * 发送邮件配置模型
 *
 * @版本： V1.0.0
 * @版权： scip
 * @作者： scip开发平台组
 * @日期： 2021/4/20 14:27
 */
@Data
public class EmailModel {
    private String emailPop3Host;
    private String emailPop3Port;
    private String emailSmtpHost;
    private String emailSmtpPort;
    private String emailSenderName;
    private String emailAccount;
    private String emailPassword;
    private String emailSsl;

    private String emailToUsers;
    private String emailContent;
    private String emailTitle;
}
