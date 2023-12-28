package scip.engine.model.flowtask;

import scip.engine.model.flowmessage.FlowMsgModel;
import scip.base.UserInfo;
import lombok.AllArgsConstructor;
import lombok.Data;


/**
 * 流程监控器参数模型
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */

@Data
@AllArgsConstructor
public class WorkJobModel {
    /**
     * 任务id
     */
    private String taskId;

    /**
     * 任务对象
     */
    private FlowMsgModel flowMsgModel;

    /**
     * 用户信息
     */
    private UserInfo userInfo;

}
