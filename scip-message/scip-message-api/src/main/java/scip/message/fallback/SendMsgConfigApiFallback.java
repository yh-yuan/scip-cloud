package scip.message.fallback;

import scip.message.SendMsgConfigApi;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * 调用系统消息Api降级处理
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Component
public class SendMsgConfigApiFallback implements SendMsgConfigApi {

    @Override
    public void updateUsed(@RequestParam("id") String id, @RequestParam("idList") List<String> idList) {

    }

}
