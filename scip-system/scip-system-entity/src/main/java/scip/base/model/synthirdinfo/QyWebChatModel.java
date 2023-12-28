package scip.base.model.synthirdinfo;

import lombok.Data;

/**
 * 企业微信的模型
 *
 * @版本： V1.0.0
 * @版权： scip
 * @作者： scip
 * @日期： 2021/5/25 14:18
 */
@Data
public class QyWebChatModel {
    private String qyhCorpId;
    private String qyhAgentId;
    private String qyhAgentSecret;
    private String qyhCorpSecret;
}
