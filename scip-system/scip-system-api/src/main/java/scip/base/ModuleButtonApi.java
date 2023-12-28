package scip.base;

import scip.base.entity.ModuleButtonEntity;
import scip.base.fallback.ModuleButtonApiFallback;
import scip.utils.FeignName;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

/**
 * @author ：scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@FeignClient(name = FeignName.SYSTEM_SERVER_NAME , fallback = ModuleButtonApiFallback.class, path = "/ModuleButton")
public interface ModuleButtonApi {
    @GetMapping("/getList")
    List<ModuleButtonEntity> getList();
}
