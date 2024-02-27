package scip.controller.aop;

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
     * @author
     * @version V3.1.0
     * @copyright
     * @date 2021/3/15 17:12
     */
    @Slf4j
//    @Aspect
//    @Component
//    @Order(1)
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
