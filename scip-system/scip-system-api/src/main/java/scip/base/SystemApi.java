package scip.base;

import scip.base.entity.SystemEntity;
import scip.base.fallback.SystemApiFallback;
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
@FeignClient(name = FeignName.SYSTEM_SERVER_NAME, fallback = SystemApiFallback.class, path = "/System")
public interface SystemApi {

    /**
     * 获取主系统列表
     *
     * @return
     */
    @GetMapping("/getMainSystem")
    SystemEntity getMainSystem();

    /**
     * 获取列表
     *
     * @return
     */
    @GetMapping("/getList")
    List<SystemEntity> getList(@RequestParam(value = "keyword", required = false) String keyword, @RequestParam(value = "filterEnableMark", required = false) Boolean filterEnableMark);

    /**
     * 通过ids获取系统信息
     *
     * @param collect
     * @return
     */
    @PostMapping("/getListByIds")
    List<SystemEntity> getListByIds(@RequestBody List<String> collect);

    /**
     * 通过id获取系统信息
     *
     * @param systemId
     * @return
     */
    @GetMapping("/getInfoById")
    SystemEntity getInfoById(@RequestParam("systemId") String systemId);

    /**
     * 通过id获取系统信息
     *
     * @param interfaceoauthId
     * @return
     */
    @GetMapping("/getInfoByInterfaceId")
    SystemEntity getInfoByInterfaceId(@RequestParam("interfaceoauthId") String interfaceoauthId);

    /**
     * 获取主系统
     *
     * @param systemIds
     * @return
     */
    @PostMapping("/getMainSys")
    List<SystemEntity> getMainSys(@RequestBody List<String> systemIds);
}
