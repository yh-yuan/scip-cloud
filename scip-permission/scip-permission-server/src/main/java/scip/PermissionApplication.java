package scip;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import scip.intercept.ScipTenantHandler;
import scip.intercept.ScipTenantLineInnerInterceptor;

/**
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@SpringBootApplication
@EnableFeignClients
public class PermissionApplication {

    public static void main(String[] args) {
        SpringApplication.run(PermissionApplication.class, args);
        System.out.println("permission启动成功");
    }


    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();

        // 数据权限
//        TenantLineInnerInterceptor tenantLineInnerInterceptor=new TenantLineInnerInterceptor();
        ScipTenantHandler scipTenantHandler = new ScipTenantHandler();
        ScipTenantLineInnerInterceptor tenantLineInnerInterceptor =  new ScipTenantLineInnerInterceptor(scipTenantHandler);
        interceptor.addInnerInterceptor(tenantLineInnerInterceptor);
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
        return interceptor;
    }
}
