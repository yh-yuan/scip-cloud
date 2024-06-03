package scip.base.fallback;

import scip.base.PermissionRedisApi;
import org.springframework.stereotype.Component;

/**
 * @author ：scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Component
public class PermissionRedisFallback implements PermissionRedisApi {


    @Override
    public void queryPermission(){
        System.out.println("*****************");
    }
}
