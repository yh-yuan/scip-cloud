package scip.base;

import org.apache.ibatis.annotations.Param;
import scip.base.entity.InterfaceOauthEntity;
import scip.base.entity.SysConfigEntity;
import scip.model.BaseSystemInfo;
import scip.base.fallback.SysConfigApiFallback;
import scip.utils.FeignName;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * 调用系统配置Api
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@FeignClient(name = FeignName.SYSTEM_SERVER_NAME, fallback = SysConfigApiFallback.class, path = "/SysConfig")
public interface SysConfigApi {

    /**
     * 获取BaseSystemInfo
     *
     * @param tenantId
     * @param dbName
     * @return
     */
    @GetMapping("/getInfo")
    BaseSystemInfo getSysInfo(@RequestParam("tenantId") String tenantId, @RequestParam(value="dbName",required = false) String dbName, @RequestParam("isAssign") boolean isAssign);

    /**
     * 获取系统配置
     *
     * @return
     */

    @GetMapping("/getSysConfigInfo")
    BaseSystemInfo getSysConfigInfo();

    /**
     * 获取系统配置信息
     *
     * @param type
     * @return
     */
    @GetMapping("/getSysConfigInfoByType")
    List<SysConfigEntity> getSysConfigInfoByType(@RequestParam("type") String type, @RequestParam("tenantId") String tenantId, @RequestParam("dbName") String dbName, @RequestParam("isAssign") boolean isAssign);



    @GetMapping("/getListByIds")
    List<InterfaceOauthEntity> getListByIds();

}
