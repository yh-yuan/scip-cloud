package scip.service;

import com.baomidou.mybatisplus.extension.service.IService;
import scip.entity.FlowFormRelationEntity;

import java.util.List;

/**
 * 流程表单关联
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
public interface FlowFormRelationService extends IService<FlowFormRelationEntity> {
    /**
     * 根据流程id保存关联表单
     * @param
     * @return
     * @copyright 上海建科
     *
     */
    void saveFlowIdByFormIds(String flowId,   List<String> formIds);
    /**
     * 根据表单id查询是否存在引用
     * @param
     * @return
     * @copyright 上海建科
     *
     */
    List<FlowFormRelationEntity> getListByFormId(String formId);
}
