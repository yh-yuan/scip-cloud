package scip.base;

import scip.base.entity.ModuleFormEntity;
import scip.base.fallback.ModuleFormApiFallback;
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
@FeignClient(name = FeignName.SYSTEM_SERVER_NAME , fallback = ModuleFormApiFallback.class, path = "/ModuleForm")
public interface ModuleFormApi {
    @GetMapping("/getList")
    List<ModuleFormEntity> getList();
}
