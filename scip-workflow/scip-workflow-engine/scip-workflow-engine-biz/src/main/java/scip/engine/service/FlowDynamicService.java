package scip.engine.service;

import scip.engine.enums.FlowStatusEnum;
import scip.engine.model.flowengine.FlowModel;
import scip.exception.WorkFlowException;

/**
 * 在线开发工作流
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
public interface FlowDynamicService {

    /**
     * 流程数据
     *
     * @param flowModel
     */
    void flowTask(FlowModel flowModel, FlowStatusEnum flowStatus, String formId) throws WorkFlowException;

    /**
     * 保存流程
     * @param flowModel
     * @throws WorkFlowException
     */
    void createOrUpdate(FlowModel flowModel) throws WorkFlowException;

    /**
     * 批量保存流程
     * @param flowModel
     * @throws WorkFlowException
     */
    void batchCreateOrUpdate(FlowModel flowModel)throws WorkFlowException;
}
