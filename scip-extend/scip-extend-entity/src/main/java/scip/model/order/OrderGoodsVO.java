package scip.model.order;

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
public class OrderGoodsVO {
    private String id;
    private String code;
    private String text;
    private String specifications;
    private String unit;
    private String price;
}
