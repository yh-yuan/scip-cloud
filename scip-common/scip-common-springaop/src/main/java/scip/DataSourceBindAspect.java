package scip;

/**
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */

import scip.base.UserInfo;
import scip.config.ConfigValueUtil;
import scip.database.util.NotTenantPluginHolder;
import scip.util.data.DataSourceContextHolder;
import scip.util.StringUtil;
import scip.util.UserProvider;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Slf4j
//@Aspect
//@Component
//@Order(1)
public class DataSourceBindAspect {

    @Autowired
    UserProvider userProvider;
    @Autowired
    private ConfigValueUtil configValueUtil;

    @Pointcut("!execution(* scip.*.LoginController.login(..)) && (execution(* com.xxl.job.scip.controller.*.*(..)) || execution(* scip.controller.*.*(..)) || execution(* scip.*.controller.*.*(..)))")
    public void bindDataSource() {

    }

    /**
     * NoDataSourceBind 不需要绑定数据库的注解
     *
     * @param pjp
     * @return
     * @throws Throwable
     */
    @Around("bindDataSource() && !@annotation(scip.util.NoDataSourceBind)")
    public Object doAroundService(ProceedingJoinPoint pjp) throws Throwable {
        if (configValueUtil.isMultiTenancy()) {
            UserInfo userInfo = userProvider.get();
            if (StringUtil.isNotEmpty(userInfo.getTenantId()) && StringUtil.isNotEmpty(userInfo.getTenantDbConnectionString())) {
                DataSourceContextHolder.setDatasource(userInfo.getTenantId(), userInfo.getTenantDbConnectionString(), userInfo.isAssignDataSource());
                if (DataSourceContextHolder.isAssignDataSource()) {
                    return pjp.proceed();
                }
                Object obj = pjp.proceed();
                return obj;
            }
            log.error("租户" + userInfo.getTenantId() + "数据库不存在");
            return null;
        }
        Object obj = pjp.proceed();
        return obj;
    }


    /**
     * NoDataSourceBind 不需要绑定数据库的注解 加入不切租户库标记
     *
     * @param pjp
     * @return
     * @throws Throwable
     */
    @Around("bindDataSource() && @annotation(scip.util.NoDataSourceBind)")
    public Object doAroundService2(ProceedingJoinPoint pjp) throws Throwable {
        try{
            NotTenantPluginHolder.setNotSwitchAlwaysFlag();
            return pjp.proceed();
        }finally {
            NotTenantPluginHolder.clearNotSwitchAlwaysFlag();
        }
    }
}

