package scip.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * app常用数据
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class AppDataListVO {
    private String id;
    private String objectId;
    @ApiModelProperty(value = "数据")
    private String objectData;
}
