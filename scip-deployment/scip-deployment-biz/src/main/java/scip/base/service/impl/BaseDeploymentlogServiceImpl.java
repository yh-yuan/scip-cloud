package scip.base.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import scip.base.entity.BaseDeploymentlog;
import scip.base.mapper.BaseDeploymentlogMapper;
import scip.base.service.BaseDeploymentlogService;

import java.util.Collection;
import java.util.Map;
import java.util.function.Function;

/**
* @description 针对表【base_deploymentlog(热部署日志)】的数据库操作Service实现
*/
@Service
public class BaseDeploymentlogServiceImpl extends ServiceImpl<BaseDeploymentlogMapper, BaseDeploymentlog>
    implements BaseDeploymentlogService {

    @Override
    public boolean saveBatch(Collection<BaseDeploymentlog> entityList, int batchSize) {
        return false;
    }

    @Override
    public boolean saveOrUpdateBatch(Collection<BaseDeploymentlog> entityList, int batchSize) {
        return false;
    }

    @Override
    public boolean updateBatchById(Collection<BaseDeploymentlog> entityList, int batchSize) {
        return false;
    }

    @Override
    public boolean saveOrUpdate(BaseDeploymentlog entity) {
        return false;
    }

    @Override
    public BaseDeploymentlog getOne(Wrapper<BaseDeploymentlog> queryWrapper, boolean throwEx) {
        return null;
    }

    @Override
    public Map<String, Object> getMap(Wrapper<BaseDeploymentlog> queryWrapper) {
        return null;
    }

    @Override
    public <V> V getObj(Wrapper<BaseDeploymentlog> queryWrapper, Function<? super Object, V> mapper) {
        return null;
    }

    @Override
    public Class<BaseDeploymentlog> getEntityClass() {
        return null;
    }
}




