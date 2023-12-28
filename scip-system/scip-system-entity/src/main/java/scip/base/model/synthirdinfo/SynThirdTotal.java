package scip.base.model.synthirdinfo;

import lombok.Data;

import java.util.Date;

/**
 * 同步统计信息模型
 *
 * @版本： V1.0.0
 * @版权： scip
 * @作者： scip
 * @日期： 2021/5/10 11:21
 */
@Data
public class SynThirdTotal {
    /**
     * 同步类型
     */
    private String synType;
    /**
     * 记录总数
     */
    private Integer recordTotal;
    /**
     * 同步成功记录数
     */
    private Long synSuccessCount;
    /**
     * 同步失败记录数
     */
    private Long synFailCount;
    /**
     * 未同步记录数
     */
    private Long unSynCount;
    /**
     * 最后同步时间
     */
    private Date synDate;

}
