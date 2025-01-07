package scip.base.fallback;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import scip.base.ModuleApi;
import scip.base.entity.ModuleEntity;
import scip.base.model.online.VisualMenuModel;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
/**
 * 调用系统菜单Api降级处理
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Component
public class ModuleApiFallback implements ModuleApi {

    @Override
    @GetMapping("/getMenuIdByModuleIdForApp")
    public String getMenuIdByModuleIdForApp(@RequestParam("moduleId") String moduleId) {
        return null;
    }

    @Override
    public List<ModuleEntity> getList() {
        return new ArrayList<>();
    }

    @Override
    public List<ModuleEntity> getListByTenantId(String tenantId) {
        return new ArrayList<>();
    }

    @Override
    public List<ModuleEntity> getList(String id) {
        return  new ArrayList<>();
    }

    @Override
    public List<ModuleEntity> getModuleList(String ModuleId) {
        return new ArrayList<>();
    }

    @Override
    public ModuleEntity getModuleByList(String moduleId) {
        return null;
    }

    @Override
    public Integer pubulish(VisualMenuModel visualMenuModel) {
        return 4;
    }

    @Override
    public List<ModuleEntity> getModuleByIdList(List<String> objectIdList) {
        return new ArrayList<>();
    }
}
