package scip.message;

import scip.message.fallback.SendMsgConfigApiFallback;
import scip.utils.FeignName;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * 调用发送配置Api
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@FeignClient(name = FeignName.MESSAGE_SERVER_NAME, fallback = SendMsgConfigApiFallback.class,path = "/SendMessageConfig")
public interface SendMsgConfigApi {

    /**
     * 修改发送配置usedId
     *
     * @param id
     * @return
     */
    @PostMapping("/updateUsed")
    void updateUsed(@RequestParam("id") String id,@RequestParam("idList") List<String> idList);


}
