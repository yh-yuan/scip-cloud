package scip.model.order;

import scip.base.PaginationTime;
import lombok.Data;

/**
 * 订单信息
 *
 * @author scip开发平台组
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class PaginationOrder extends PaginationTime {
    private  String enabledMark;
}
