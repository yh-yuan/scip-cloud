package scip.base;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import scip.base.fallback.PermissionRedisFallback;
import scip.utils.FeignName;

/**
 *
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@FeignClient(name = FeignName.SYSTEM_SERVER_NAME, fallback = PermissionRedisFallback.class, path = "/permissionRedis")
public interface PermissionRedisApi {


    /**
     * 数据加入缓存
     *
     * @param
     * @return
     */
    @PostMapping("/queryPermission")
    void queryPermission();



}
