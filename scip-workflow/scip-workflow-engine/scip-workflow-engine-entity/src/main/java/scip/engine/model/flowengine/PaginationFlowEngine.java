package scip.engine.model.flowengine;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModelProperty;
import scip.base.Pagination;
import lombok.Data;

/**
 *
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class PaginationFlowEngine extends Pagination {
    private Integer enabledMark;
    @ApiModelProperty(hidden = true)
    @JsonIgnore
    private Integer type;
}
