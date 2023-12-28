package scip.base;

import scip.base.fallback.UserOnlineApiFallback;
import scip.base.model.UserOnlineModel;
import scip.utils.FeignName;
import scip.base.ActionResult;
import scip.base.Page;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
/**
 * 调用在线用户Api
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@FeignClient(name = FeignName.SYSTEM_SERVER_NAME , fallback = UserOnlineApiFallback.class, path = "/Permission/OnlineUser")
public interface UserOnlineApi {

}
