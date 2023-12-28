package scip.base;

import scip.base.entity.DataInterfaceEntity;
import scip.utils.FeignName;
import scip.base.fallback.DataInterFaceApiFallback;
import scip.base.ActionResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 调用数据接口Api
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@FeignClient(name = FeignName.SYSTEM_SERVER_NAME, fallback = DataInterFaceApiFallback.class, path = "/DataInterface")
public interface DataInterFaceApi {

    /**
     * 通过id获取数据接口信息
     *
     * @param id
     * @return
     */
    @GetMapping("/getDataInterfaceInfo")
    DataInterfaceEntity getDataInterfaceInfo(@RequestParam("id") String id, @RequestParam("tenantId") String tenantId);

    /**
     * 通过id获取数据接口信息
     *
     * @param id
     * @return
     */
    @PostMapping("/{id}")
    ActionResult getDataInterfaceInfo(@PathVariable("id") String id, @RequestBody Map<String, String> parameterMap);
    /**
     * 通过id获取数据接口信息
     *
     * @param id
     * @return
     */
    @PostMapping("/getDataInterfaceInfo/{id}")
    ActionResult getDataInterfaceInfo(@PathVariable("id") String id);

    /**
     * 调用数据接口
     *
     * @param id
     * @param tenantId
     * @param map
     * @return
     */
    @PostMapping("/invokeById")
    ActionResult invokeById(@RequestParam("id") String id, @RequestParam(value = "tenantId", required = false) String tenantId, @RequestBody Map<String, String> map);
}
