package scip.base.service;

import com.baomidou.mybatisplus.extension.service.IService;
import scip.base.entity.BaseDeploymentsublog;

/**
* @description 针对表【base_deploymentsublog(热部署日志详情)】的数据库操作Service
*/
public interface BaseDeploymentsublogService extends IService<BaseDeploymentsublog> {

    void saveSubLogTable(String taskId, String messageBody, String status, String remark);

    public int insertDeploymentsublog(BaseDeploymentsublog baseDeploymentsublog);

}
