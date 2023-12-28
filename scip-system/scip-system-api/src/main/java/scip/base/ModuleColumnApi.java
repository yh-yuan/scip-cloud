package scip.base;

import scip.base.entity.ModuleColumnEntity;
import scip.base.fallback.ModuleColumnApiFallback;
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
@FeignClient(name = FeignName.SYSTEM_SERVER_NAME , fallback = ModuleColumnApiFallback.class, path = "/ModuleColumn")
public interface ModuleColumnApi {
    @GetMapping("/getList")
    List<ModuleColumnEntity> getList();
}
