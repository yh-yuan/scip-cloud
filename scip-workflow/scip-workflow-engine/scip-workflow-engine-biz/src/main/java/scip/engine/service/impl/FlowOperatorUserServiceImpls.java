package scip.engine.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import scip.engine.entity.FlowOperatorUserEntity;
import scip.engine.mapper.FlowOperatorUserMapper;
import scip.engine.service.FlowOperatorUserService;
import scip.util.RandomUtil;
import scip.util.StringUtil;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

/**
 * 流程依次审批用户
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 */
@Service
public class FlowOperatorUserServiceImpls extends ServiceImpl<FlowOperatorUserMapper, FlowOperatorUserEntity> implements FlowOperatorUserService {

    @Override
    public List<FlowOperatorUserEntity> getList(String taskId) {
        return getTaskList(taskId, null);
    }

    @Override
    public FlowOperatorUserEntity getInfo(String id) {
        QueryWrapper<FlowOperatorUserEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(FlowOperatorUserEntity::getId, id);
        return this.getOne(queryWrapper);
    }

    @Override
    public FlowOperatorUserEntity getTaskInfo(String id) {
        QueryWrapper<FlowOperatorUserEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(FlowOperatorUserEntity::getTaskId, id);
        return this.getOne(queryWrapper);
    }

    @Override
    public List<FlowOperatorUserEntity> getTaskList(String taskId, String taskNodeId) {
        QueryWrapper<FlowOperatorUserEntity> queryWrapper = new QueryWrapper<>();
        if (StringUtil.isNotEmpty(taskId)) {
            queryWrapper.lambda().eq(FlowOperatorUserEntity::getTaskId, taskId);
        }
        if (StringUtil.isNotEmpty(taskNodeId)) {
            queryWrapper.lambda().eq(FlowOperatorUserEntity::getTaskNodeId, taskNodeId);
        }
        queryWrapper.lambda().orderByAsc(FlowOperatorUserEntity::getSortCode);
        return this.list(queryWrapper);
    }

    @Override
    public void create(List<FlowOperatorUserEntity> list) {
        for (FlowOperatorUserEntity entity : list) {
            entity.setId(RandomUtil.uuId());
            this.save(entity);
        }
    }

    @Override
    public void update(String id, FlowOperatorUserEntity entity) {
        entity.setId(id);
        this.updateById(entity);
    }

    @Override
    public void delete(FlowOperatorUserEntity entity) {
        if (entity != null) {
            this.removeById(entity.getId());
        }
    }

    @Override
    public void deleteByTaskId(String taskId) {
        QueryWrapper<FlowOperatorUserEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(FlowOperatorUserEntity::getTaskId, taskId);
        this.remove(queryWrapper);
    }

    @Override
    public void updateReject(String taskId, Set<String> taskNodeId) {
        if (taskNodeId.size() > 0) {
            QueryWrapper<FlowOperatorUserEntity> queryWrapper = new QueryWrapper<>();
            queryWrapper.lambda().eq(FlowOperatorUserEntity::getTaskId, taskId);
            queryWrapper.lambda().in(FlowOperatorUserEntity::getTaskNodeId, taskNodeId);
            this.remove(queryWrapper);
        }
    }
}
