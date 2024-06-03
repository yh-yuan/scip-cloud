package scip;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import scip.base.PermissionRedisApi;
import scip.util.RedisUtil;

import javax.annotation.Resource;

@SpringBootApplication
@EnableFeignClients
public class SystemApplication {
    @Resource
    PermissionRedisApi permissionRedisApi;

    @Autowired
    private RedisUtil redisUtil;

    public static void main(String[] args) {
        SpringApplication.run(SystemApplication.class, args);
        System.out.println("System启动成功");
    }


    //@Bean
   /* public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();

        // 数据权限
//        TenantLineInnerInterceptor tenantLineInnerInterceptor=new TenantLineInnerInterceptor();
        ScipTenantHandler scipTenantHandler = new ScipTenantHandler();
        ScipTenantLineInnerInterceptor tenantLineInnerInterceptor =  new ScipTenantLineInnerInterceptor(scipTenantHandler);
        interceptor.addInnerInterceptor(tenantLineInnerInterceptor);
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
        return interceptor;
    }*/

//    public void queryPermission() {
//        permissionRedisApi.queryPermission();
//        Object obj = redisUtil.getString("permission");
//        System.out.println(obj);
//    }
}
