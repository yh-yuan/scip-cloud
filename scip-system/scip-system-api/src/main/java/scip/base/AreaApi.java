package scip.base;

import scip.base.entity.ProvinceEntity;
import scip.base.fallback.AreaApiFallback;
import scip.utils.FeignName;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 获取行政区划Api
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@FeignClient(name = FeignName.SYSTEM_SERVER_NAME , fallback = AreaApiFallback.class, path = "/Area")
public interface AreaApi {
    /**
     * 获取行政区划列表
     * @param id
     * @return
     */
    @GetMapping("/getList/{id}")
    List<ProvinceEntity> getList(@PathVariable("id") String id);

    /**
     * 获取行政区划列表
     * @param ids
     * @return
     */
    @PostMapping("/getByIdList")
    List<ProvinceEntity> getByIdList(@RequestBody List<String> ids);

    @GetMapping("/getAllProList")
    List<ProvinceEntity> getAllProList();

    @GetMapping("/getProListBytype/{type}")
    List<ProvinceEntity> getProListBytype(@PathVariable("type") String type);

    @PostMapping("/getProvinceByParent")
    ProvinceEntity getProListBytype(@RequestParam("id") String id,@RequestBody List<String> parentIds);
}
