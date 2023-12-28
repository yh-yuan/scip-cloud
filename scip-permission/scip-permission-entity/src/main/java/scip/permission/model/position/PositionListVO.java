package scip.permission.model.position;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class PositionListVO {
    private String id;
    private String fullName;
    private String enCode;
    private String type;
    private Long creatorTime;
    private String description;
    private String department;
    private Integer enabledMark;
    @ApiModelProperty(value = "排序")
    private Long sortCode;
    private String organizeId;
}
