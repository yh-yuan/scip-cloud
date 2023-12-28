package scip.engine.service;

import com.baomidou.mybatisplus.extension.service.IService;
import scip.engine.entity.FlowEngineVisibleEntity;
import scip.engine.model.flowtask.FlowAssistModel;

import java.util.List;

/**
 * 流程可见
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
public interface FlowEngineVisibleService extends IService<FlowEngineVisibleEntity> {

    /**
     * 列表
     *
     * @param flowIdList 流程主键
     * @return
     */
    List<FlowEngineVisibleEntity> getList(List<String> flowIdList);

    /**
     * 列表
     *
     * @return
     */
    List<FlowEngineVisibleEntity> getList();

    /**
     * 可见流程列表
     *
     * @param userId 用户主键
     * @return
     */
    List<FlowEngineVisibleEntity> getVisibleFlowList(String userId);

    /**
     * 可见流程列表
     *
     * @param userId 用户主键
     * @return
     */
    List<FlowEngineVisibleEntity> getVisibleFlowList(String userId, String type);

    /**
     * 删除流程可见
     */
    void deleteVisible(String flowId);

    /**
     * 保存协管数据
     */
    void assistList(FlowAssistModel assistModel);
}
