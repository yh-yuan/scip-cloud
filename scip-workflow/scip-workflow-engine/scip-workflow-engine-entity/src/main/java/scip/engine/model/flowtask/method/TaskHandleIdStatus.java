package scip.engine.model.flowtask.method;

import scip.engine.entity.FlowTaskNodeEntity;
import scip.engine.model.flowengine.FlowModel;
import scip.engine.model.flowengine.shuntjson.nodejson.ChildNodeList;
import scip.base.UserInfo;
import lombok.Data;

import java.util.List;

/**
 * @author ：scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class TaskHandleIdStatus {
    /**
     * 审批类型（0：拒绝，1：同意）
     **/
    private Integer status;
    /**
     * 当前节点属性
     **/
    private ChildNodeList nodeModel;
    /**
     * 用户
     **/
    private UserInfo userInfo;
    /**
     * 审批对象
     **/
    private FlowModel flowModel;
    /**
     * 节点list
     **/
    private List<FlowTaskNodeEntity> taskNodeList;

}
