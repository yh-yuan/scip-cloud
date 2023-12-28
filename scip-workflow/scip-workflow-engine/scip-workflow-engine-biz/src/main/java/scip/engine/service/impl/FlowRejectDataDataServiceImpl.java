package scip.engine.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import scip.engine.entity.FlowRejectDataEntity;
import scip.engine.mapper.FlowRejectDataMapper;
import scip.engine.service.FlowRejectDataService;
import scip.util.RandomUtil;
import org.springframework.stereotype.Service;

/**
 * 销售订单明细
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Service
public class FlowRejectDataDataServiceImpl extends ServiceImpl<FlowRejectDataMapper, FlowRejectDataEntity> implements FlowRejectDataService {

    @Override
    public void createOrUpdate(FlowRejectDataEntity rejectEntity) {
        this.saveOrUpdate(rejectEntity);
    }

    @Override
    public void create(FlowRejectDataEntity rejectEntity) {
        if(rejectEntity.getId()==null) {
            rejectEntity.setId(RandomUtil.uuId());
        }
        this.save(rejectEntity);
    }

    @Override
    public void update(String id, FlowRejectDataEntity rejectEntity) {
        rejectEntity.setId(id);
        this.updateById(rejectEntity);
    }

    @Override
    public FlowRejectDataEntity getInfo(String id) {
        QueryWrapper<FlowRejectDataEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(FlowRejectDataEntity::getId, id);
        return this.getOne(queryWrapper);
    }

}
