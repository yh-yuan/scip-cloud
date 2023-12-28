package scip.base;

import scip.base.entity.ModuleEntity;
import scip.base.fallback.ModuleApiFallback;
import scip.base.model.online.VisualMenuModel;
import scip.utils.FeignName;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;
/**
 * 调用系统菜单Api
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@FeignClient(name = FeignName.SYSTEM_SERVER_NAME , fallback = ModuleApiFallback.class, path = "/Menu")
public interface ModuleApi {

    /**
     * 列表
     *
     * @return
     */
    @GetMapping("/getList")
    List<ModuleEntity> getList();

    @GetMapping("/getListById/{id}")
    List<ModuleEntity> getList(@PathVariable("id") String id);

    @GetMapping("/getListByModuleId/{ModuleId}")
    List<ModuleEntity> getModuleList(@PathVariable("ModuleId") String ModuleId);

    @GetMapping("/getInfoById")
    ModuleEntity getModuleByList(@RequestParam("ModuleId") String moduleId);

    @PostMapping("/pubulishToSys")
    Integer pubulish(@RequestBody(required = false) VisualMenuModel visualMenuModel);
}
