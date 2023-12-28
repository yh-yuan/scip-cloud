package scip.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * app应用
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class AppPositionVO {
    @ApiModelProperty(value = "岗位id")
    private String id;
    @ApiModelProperty(value = "岗位名称")
    private String name;
}
