package scip.permission.model.position;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 通过组织id获取岗位列表
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class PositionVo implements Serializable {
    private String id;

    @ApiModelProperty(value = "名称")
    private String  fullName;
}
