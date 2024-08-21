package scip.engine.model.flowtask;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModelProperty;
import scip.base.PaginationTime;
import lombok.Data;

/**
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class PaginationFlowTask extends PaginationTime {
    /**
     * 所属流程
     **/
    private String flowId;
    /**
     * 所属分类
     **/
    private String flowCategory;
    private String creatorUserId;
    private Integer status;
    @ApiModelProperty(hidden = true)
    @JsonIgnore
    private Integer isBatch;
    private String nodeCode;
    private Integer flowUrgent;
    @ApiModelProperty(hidden = true)
    @JsonIgnore
    private Boolean delegateType = false;
    @ApiModelProperty(hidden = true)
    @JsonIgnore
    private Boolean id = false;

    private String systemId;
}
