package scip.portal.model;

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
public class FlowTodoVO {
    public String id;

    public String fullName;

    public String enCode;

    public String flowId;

    public Integer formType;

    public Integer status;

    public String processId;

    public String taskNodeId;

    public String taskOperatorId;

    public Long creatorTime;

    public Integer type;

    private String systemName;

    private String lastOperatorUser;

}
