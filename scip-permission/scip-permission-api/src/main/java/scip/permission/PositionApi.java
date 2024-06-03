package scip.permission;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import scip.permission.entity.PositionEntity;
import scip.permission.fallback.PositionApiFallback;
import scip.utils.FeignName;

import java.util.List;
import java.util.Map;

/**
 * 获取岗位信息Api
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@FeignClient(name = FeignName.PERMISSION_SERVER_NAME, fallback = PositionApiFallback.class, path = "/Position")
public interface PositionApi {

    /**
     * 获取岗位列表
     *
     * @return
     */
    @GetMapping("/getList")
    List<PositionEntity> getList();

    /**
     * 通过Id获取岗位信息
     *
     * @param id
     * @return
     */
    @GetMapping("/queryInfoById/{id}")
    PositionEntity queryInfoById(@PathVariable("id") String id);

    /**
     * 通过岗位id获取岗位信息
     *
     * @param posiList
     * @return
     */
    @PostMapping("/getPositionName")
    List<PositionEntity> getPositionName(@RequestBody List<String> posiList);

    /**
     * 通过fullName获取岗位信息
     *
     * @param fullName
     * @return
     */
    @GetMapping("/getByFullName/{fullName}")
    PositionEntity getByFullName(@PathVariable("fullName") String fullName);

    @GetMapping("/getPosMap")
    Map<String, Object> getPosMap(@RequestParam ("type") String type);


    //todo  通过组织id获取岗位列表 getListByOrganizeIds
}
