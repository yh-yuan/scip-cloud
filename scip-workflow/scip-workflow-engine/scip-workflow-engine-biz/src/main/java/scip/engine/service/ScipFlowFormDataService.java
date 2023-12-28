package scip.engine.service;

import com.baomidou.mybatisplus.extension.service.IService;
import scip.engine.entity.FlowFormDataEntity;

public interface ScipFlowFormDataService extends IService<FlowFormDataEntity> {

    void create(FlowFormDataEntity entity);

    FlowFormDataEntity getOne(String id, String formId);

}
