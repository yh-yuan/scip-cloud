package scip.base.service;

import com.baomidou.mybatisplus.extension.service.IService;
import scip.base.entity.BaseTenantResource;
import scip.base.entity.ConfModel;

import java.util.Map;

/**
* @description 针对表【base_tenant_resource】的数据库操作Service
*/
public interface BaseTenantResourceService extends IService<BaseTenantResource> {

    void executeAsyncTask(String id) throws Exception;

    Map getList(String id);

    Map discovery(String id);

    Map getConfigs(String id);

    Map updateConfig(ConfModel confModel);

    BaseTenantResource selectByPrimaryKey(String fId);

}
