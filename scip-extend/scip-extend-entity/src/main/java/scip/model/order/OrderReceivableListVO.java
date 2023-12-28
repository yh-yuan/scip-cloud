package scip.model.order;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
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
public class OrderReceivableListVO {
    @ApiModelProperty(value = "自然主键")
    private String id;
    @ApiModelProperty(value = "收款日期")
    private Long receivableDate;
    @ApiModelProperty(value = "收款比率")
    private Integer receivableRate;
    @ApiModelProperty(value = "收款金额")
    private String receivableMoney;
    @ApiModelProperty(value = "收款方式")
    private String receivableMode;
    @ApiModelProperty(value = "收款摘要")
    @JsonProperty("abstract")
    private String fabstract;
}
