package scip.engine.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import scip.engine.entity.FlowUserEntity;
import scip.engine.mapper.FlowUserMapper;
import scip.engine.service.FlowUserService;
import scip.util.RandomUtil;
import org.springframework.stereotype.Service;

/**
 * 流程发起用户信息
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 */
@Service
public class FlowUserServiceImpls extends ServiceImpl<FlowUserMapper, FlowUserEntity> implements FlowUserService {

    @Override
    public FlowUserEntity getInfo(String id) {
        QueryWrapper<FlowUserEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(FlowUserEntity::getId, id);
        return this.getOne(queryWrapper);
    }

    @Override
    public FlowUserEntity getTaskInfo(String id) {
        QueryWrapper<FlowUserEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(FlowUserEntity::getTaskId, id);
        return this.getOne(queryWrapper);
    }

    @Override
    public void create(FlowUserEntity entity) {
        entity.setId(RandomUtil.uuId());
        this.save(entity);
    }

    @Override
    public void update(String id, FlowUserEntity entity) {
        entity.setId(id);
        this.updateById(entity);
    }

    @Override
    public void delete(FlowUserEntity entity) {
        if (entity != null) {
            this.removeById(entity.getId());
        }
    }

    @Override
    public void deleteByTaskId(String taskId){
        QueryWrapper<FlowUserEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(FlowUserEntity::getTaskId, taskId);
        this.remove(queryWrapper);
    }
}
