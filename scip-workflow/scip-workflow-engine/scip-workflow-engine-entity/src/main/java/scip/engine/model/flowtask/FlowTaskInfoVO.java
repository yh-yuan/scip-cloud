package scip.engine.model.flowtask;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class FlowTaskInfoVO {
    @ApiModelProperty(value = "主键id")
    private String id;
    @ApiModelProperty(value = "引擎id")
    private String flowId;
    @ApiModelProperty(value = "界面数据")
    private String data;
}
