package scip.portal;


import scip.portal.fallback.PortalApiFallback;
import scip.portal.model.PortalSelectModel;
import scip.utils.FeignName;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

/**
 * 可视化门户
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@FeignClient(name = FeignName.VUSUALDEV_SERVER_NAME , fallback = PortalApiFallback.class,path = "/Portal")
public interface PortalApi {

    @GetMapping("/getList/{type}")
    List<PortalSelectModel> getList(@PathVariable("type") String type);
}
