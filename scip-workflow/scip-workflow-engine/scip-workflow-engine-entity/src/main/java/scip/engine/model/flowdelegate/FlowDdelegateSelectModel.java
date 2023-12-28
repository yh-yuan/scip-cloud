package scip.engine.model.flowdelegate;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 流程设计
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
@Accessors(chain = true)
public class FlowDdelegateSelectModel {

    private String userId;

    private String toUserId;
    private String type;

    private Long startTime;

    private Long endTime;

    private String flowId;
}
