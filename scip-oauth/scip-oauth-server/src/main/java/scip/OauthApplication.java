package scip;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import scip.intercept.ScipTenantHandler;
import scip.intercept.ScipTenantLineInnerInterceptor;

/**
 * 鉴权启动程序
 *
 * @author scip
 */
@SpringBootApplication
@EnableFeignClients
@EnableDubbo
public class OauthApplication {

    public static void main(String[] args) {
        SpringApplication.run(OauthApplication.class, args);
        System.out.println("鉴权启动成功");
    }

   // @Bean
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
