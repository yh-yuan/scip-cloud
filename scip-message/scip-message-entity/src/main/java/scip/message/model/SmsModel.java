package scip.message.model;

import lombok.Data;

/**
 * 发送短信配置模型
 *
 * @版本： V1.0.0
 * @版权： scip
 * @作者： scip开发平台组
 * @日期： 2021/4/20 14:22
 */
@Data
public class SmsModel {
    /**
     * 阿里
     */
    private String aliAccessKey;
    private String aliSecret;

    /**
     * 腾讯
     */
    private String tencentSecretId;
    private String tencentSecretKey;
    private String tencentAppId;
    private String tencentAppKey;

}
