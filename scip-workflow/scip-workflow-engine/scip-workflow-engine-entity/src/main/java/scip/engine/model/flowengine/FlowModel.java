package scip.engine.model.flowengine;

import scip.base.UserInfo;
import scip.constant.MsgCode;
import scip.engine.enums.FlowStatusEnum;
import scip.engine.model.FlowHandleModel;
import scip.engine.util.FlowNature;
import lombok.Data;

/**
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class FlowModel extends FlowHandleModel {
    /**
     * 判断新增
     **/
    private String id;
    /**
     * 引擎id
     **/
    private String flowId;
    /**
     * 流程主键
     **/
    private String processId;
    /**
     * 流程标题
     **/
    private String flowTitle;
    /**
     * 紧急程度
     **/
    private Integer flowUrgent = 1;
    /**
     * 流水号
     **/
    private String billNo = MsgCode.WF109.get();
    /**
     * 0.提交 1.保存
     **/
    private String status = FlowStatusEnum.save.getMessage();
    /**
     * 子流程
     **/
    private String parentId = FlowNature.ParentId;
    /**
     * 创建人
     **/
    private String userId;
    /**
     * 被委托人
     */
    private String delegateUser;
    /**
     * 当前经办id
     **/
    private String operatorId;
    /**
     * 回流id
     */
    private String rollbackId;
    /**
     * 是否冻结审批
     */
    private Boolean rejectUser = false;
    /**
     * 是否子流程
     **/
    private Boolean isAsync = false;
    /**
     * 用户信息
     */
    private UserInfo userInfo;
    /**
     * 定时器
     */
    private Boolean isTimer = false;
    /**
     * 变更节点
     */
    private String taskNodeId;
    /**
     * 任务主键
     */
    private String taskId;
    /**
     * false 变更 true 复活
     */
    private Boolean resurgence = false;
    /**
     * 自动审批
     */
    private Boolean voluntarily = false;

    private String flowCode;

    /**
     * 流程名称
     */
    private String flowFullName;

}
