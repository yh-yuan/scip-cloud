package scip.base.model.synthirdinfo;

import lombok.Data;

/**
 * 钉钉发送信息配置模型
 *
 * @版本： V1.0.0
 * @版权： scip
 * @作者： scip
 * @日期： 2021/4/22 14:12
 */
@Data
public class DingTalkModel {
//    private String dingAppKey;
//    private String dingAppSecret;
    private String dingSynAppKey;
    private String dingSynAppSecret;
    private String dingAgentId;
}
