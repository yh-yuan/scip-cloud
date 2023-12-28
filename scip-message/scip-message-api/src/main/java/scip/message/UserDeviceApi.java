package scip.message;

import scip.message.entity.UserDeviceEntity;
import scip.message.fallback.UserDeviceApiFallback;
import scip.utils.FeignName;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 调用发送配置Api
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@FeignClient(name = FeignName.MESSAGE_SERVER_NAME, fallback = UserDeviceApiFallback.class,path = "/UserDevice")
public interface UserDeviceApi {


    /**
     * 通过Id获取用户信息
     *
     * @param id 主键值
     * @return
     */
    @GetMapping("/getInfoByClientId/{id}")
    UserDeviceEntity getInfoByClientId(@RequestParam("id") String id);

    @PostMapping("/update/{id}")
    Boolean update(@RequestParam("id") String id, @RequestBody UserDeviceEntity userDeviceEntity);


    @PostMapping("/create")
    Boolean create(@RequestBody UserDeviceEntity userDeviceEntity);

    @PostMapping("/delete")
    void delete(@RequestBody UserDeviceEntity userDeviceEntity);
}
