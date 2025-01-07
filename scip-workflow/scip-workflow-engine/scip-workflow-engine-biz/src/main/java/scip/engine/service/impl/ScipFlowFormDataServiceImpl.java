package scip.engine.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import scip.engine.entity.FlowFormDataEntity;

import scip.engine.mapper.ScipFlowFormDataMapper;
import scip.engine.service.ScipFlowFormDataService;
import org.springframework.stereotype.Service;

@Service
public class ScipFlowFormDataServiceImpl extends ServiceImpl<ScipFlowFormDataMapper, FlowFormDataEntity> implements ScipFlowFormDataService {

    @Override
    public void create(FlowFormDataEntity entity) {
        FlowFormDataEntity flowFormDataEntity = getOne(entity.getFId(),entity.getFormId());
        if (flowFormDataEntity!=null){
            UpdateWrapper<FlowFormDataEntity> queryWrapper = new UpdateWrapper<>();
            queryWrapper.lambda().eq(FlowFormDataEntity::getFId, entity.getFId())
                    .eq(FlowFormDataEntity::getFormId, entity.getFormId())
                    .set(FlowFormDataEntity::getFormData, entity.getFormData());
            this.update(queryWrapper);
        }else {
            this.save(entity);
        }
    }

    @Override
    public FlowFormDataEntity getOne(String id, String formId) {
        try {
            QueryWrapper<FlowFormDataEntity> queryWrapper = new QueryWrapper<>();
            queryWrapper.lambda().eq(FlowFormDataEntity::getFId, id)
                    .eq(FlowFormDataEntity::getFormId, formId);
            return this.getOne(queryWrapper);
        } catch (Exception exception) {
            return null;
        }
    }

}
