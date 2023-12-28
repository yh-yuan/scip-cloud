package scip.controller.aop;

/**
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */

import scip.database.util.DataSourceUtil;
import scip.util.data.DataSourceContextHolder;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Slf4j
@Aspect
@Component
@Order(1)
public class TenantBindAspect {

    @Autowired
    private DataSourceUtil dataSourceUtil;

    @Pointcut("(execution(* scip.controller.*.*(..))  || execution(* scip.*.controller.*.*(..)))")
    public void bindDataSource() {

    }

    /**
     * NoDataSourceBind 不需要绑定数据库的注解
     *
     * @param pjp
     * @return
     * @throws Throwable
     */
    @Around("bindDataSource()")
    public Object doAroundService(ProceedingJoinPoint pjp) throws Throwable {
        DataSourceContextHolder.setDatasource(dataSourceUtil.getDbName(), dataSourceUtil.getDbName(), false);
        Object obj = pjp.proceed();

        return obj;
    }
}

