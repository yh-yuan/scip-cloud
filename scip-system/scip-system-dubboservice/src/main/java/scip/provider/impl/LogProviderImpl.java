package scip.provider.impl;

import scip.base.UserInfo;
import scip.base.entity.LogEntity;
import scip.base.service.LogService;
import scip.config.ConfigValueUtil;
import scip.provider.system.LogProvider;
import scip.util.UserProvider;
import scip.util.data.DataSourceContextHolder;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboService;
import org.apache.dubbo.rpc.RpcContext;
import org.springframework.beans.factory.annotation.Autowired;


/**
 * Dubbo服务提供者
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Slf4j
@DubboService
public class LogProviderImpl implements LogProvider {

    @Autowired
    private ConfigValueUtil configValueUtil;
    @Autowired
    private LogService logService;

    @Override
    public void writeLogAsync(String dbId, String dbName, boolean isAssign, String userId, String userName, String account, String abstracts) {
        //判断是否为多租户
        if (configValueUtil.isMultiTenancy()) {
            DataSourceContextHolder.setDatasource(dbId, dbName, isAssign);
        }
        try {
            if(log.isDebugEnabled()) {
                log.debug("写入登录日志：" + userName);
            }
            logService.WriteLogAsync(userId, userName + "/" + account, abstracts);
        } catch (Exception e) {
            log.error(e.getMessage());
        }
    }

    @Override
    public void writeLogRequest(LogEntity logEntity) {
        UserInfo userInfo = UserProvider.getUser();
        if (configValueUtil.isMultiTenancy()) {
            DataSourceContextHolder.setDatasource(userInfo.getTenantId(), userInfo.getTenantDbConnectionString(), userInfo.isAssignDataSource());
        }
        try {
            if(log.isDebugEnabled()) {
                log.debug("写入日志：" + logEntity);
            }
            logService.save(logEntity);
        } catch (Exception e) {
            log.error(e.getMessage());
        }
    }

}
