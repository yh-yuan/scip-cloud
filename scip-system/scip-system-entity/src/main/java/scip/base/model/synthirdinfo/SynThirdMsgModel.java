package scip.base.model.synthirdinfo;

import lombok.Data;

/**
 * 第三方工具的对象同步表
 *
 * @版本： V1.0.0
 * @版权： scip
 * @作者： scip
 * @日期： 2021/4/26 16:18
 */
@Data
public class SynThirdMsgModel {
    private String sysObjId;
    private String thirdObjId;
    private Integer isSynOk;
    private String errorMsg;
    private String synstate;
}
