package scip.engine.service;

import com.baomidou.mybatisplus.extension.service.IService;
import scip.engine.entity.FlowRejectDataEntity;

/**
 * 销售订单明细
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
public interface FlowRejectDataService extends IService<FlowRejectDataEntity> {

    /**
     * 新增
     * @param rejectEntity
     */
    void createOrUpdate(FlowRejectDataEntity rejectEntity);

    /**
     * 新增
     * @param rejectEntity
     */
    void create(FlowRejectDataEntity rejectEntity);

    /**
     * 更新
     * @param rejectEntity
     */
    void update(String id, FlowRejectDataEntity rejectEntity);

    /**
     * 获取信息
     * @param id
     * @return
     */
    FlowRejectDataEntity getInfo(String id);

}
