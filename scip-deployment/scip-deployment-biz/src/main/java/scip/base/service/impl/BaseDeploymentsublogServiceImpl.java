package scip.base.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import scip.base.entity.BaseDeploymentsublog;
import scip.base.mapper.BaseDeploymentsublogMapper;
import scip.base.service.BaseDeploymentsublogService;
import scip.util.RandomUtil;
import scip.util.UserProvider;

import java.util.Collection;
import java.util.Date;
import java.util.Map;
import java.util.function.Function;

/**
* @description 针对表【base_deploymentsublog(热部署日志详情)】的数据库操作Service实现
*/
@Service
public class BaseDeploymentsublogServiceImpl extends ServiceImpl<BaseDeploymentsublogMapper, BaseDeploymentsublog>
    implements BaseDeploymentsublogService {

    @Override
    public boolean saveBatch(Collection<BaseDeploymentsublog> entityList, int batchSize) {
        return false;
    }

    @Override
    public boolean saveOrUpdateBatch(Collection<BaseDeploymentsublog> entityList, int batchSize) {
        return false;
    }

    @Override
    public boolean updateBatchById(Collection<BaseDeploymentsublog> entityList, int batchSize) {
        return false;
    }

    @Override
    public boolean saveOrUpdate(BaseDeploymentsublog entity) {
        return false;
    }

    @Override
    public BaseDeploymentsublog getOne(Wrapper<BaseDeploymentsublog> queryWrapper, boolean throwEx) {
        return null;
    }

    @Override
    public Map<String, Object> getMap(Wrapper<BaseDeploymentsublog> queryWrapper) {
        return null;
    }

    @Override
    public <V> V getObj(Wrapper<BaseDeploymentsublog> queryWrapper, Function<? super Object, V> mapper) {
        return null;
    }

    @Override
    public Class<BaseDeploymentsublog> getEntityClass() {
        return null;
    }

    @Override
    public void saveSubLogTable(String taskId, String messageBody, String status, String remark) {
        BaseDeploymentsublog entity=new BaseDeploymentsublog();
        entity.setId(RandomUtil.uuId());
        entity.setCreatorTime(new Date());
        entity.setCreatorUserId(UserProvider.getLoginUserId());
        entity.setTaskId(taskId);
        entity.setMessageBody(messageBody);
        entity.setReturnStatus(status);
        entity.setRemark(remark);
        this.save(entity);
    }

    @Override
    public int insertDeploymentsublog(BaseDeploymentsublog baseDeploymentsublog) {
        return 0;
    }


}




