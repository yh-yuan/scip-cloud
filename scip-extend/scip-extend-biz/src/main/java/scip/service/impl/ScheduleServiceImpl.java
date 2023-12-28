package scip.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import scip.mapper.ScheduleMapper;
import scip.service.ScheduleService;
import scip.model.entity.ScheduleEntity;
import scip.util.DateUtil;
import scip.util.RandomUtil;
import scip.util.UserProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 日程安排
 *
 * @author scip开发平台组
 * @version V1.0.0
 * @copyright scip
 *
 */
@Service
public class ScheduleServiceImpl extends ServiceImpl<ScheduleMapper, ScheduleEntity> implements ScheduleService {

    @Autowired
    private UserProvider userProvider;

    @Override
    public List<ScheduleEntity> getList(String startTime, String endTime) {
        QueryWrapper<ScheduleEntity> queryWrapper = new QueryWrapper<>();
        Date startTimes = DateUtil.stringToDates(startTime);
        Date endTimes = DateUtil.stringToDates(endTime);
        queryWrapper.lambda().eq(ScheduleEntity::getCreatorUserId,userProvider.get().getUserId())
                .ge(ScheduleEntity::getStartTime,startTimes)
                .le(ScheduleEntity::getEndTime,endTimes)
                .orderByAsc(ScheduleEntity::getCreatorTime);
        return this.list(queryWrapper);
    }

    @Override
    public ScheduleEntity getInfo(String id) {
        QueryWrapper<ScheduleEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ScheduleEntity::getId, id);
        return this.getOne(queryWrapper);
    }

    @Override
    public void delete(ScheduleEntity entity) {
        this.removeById(entity.getId());
    }

    @Override
    public void create(ScheduleEntity entity) {
        entity.setId(RandomUtil.uuId());
        entity.setCreatorUserId(userProvider.get().getUserId());
        this.save(entity);
    }

    @Override
    public boolean update(String id, ScheduleEntity entity) {
        entity.setId(id);
        entity.setLastModifyTime(new Date());
        entity.setLastModifyUserId(userProvider.get().getUserId());
        return this.updateById(entity);
    }
}
