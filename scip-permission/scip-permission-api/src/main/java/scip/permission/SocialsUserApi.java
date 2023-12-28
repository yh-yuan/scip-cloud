package scip.permission;

import com.alibaba.fastjson.JSONObject;
import scip.base.ActionResult;
import scip.base.UserInfo;
import scip.exception.LoginException;
import scip.permission.fallback.SocialsUserApiFallback;
import scip.permission.model.socails.SocialsUserInfo;
import scip.permission.model.socails.SocialsUserVo;
import scip.util.NoDataSourceBind;
import scip.utils.FeignName;
import me.zhyd.oauth.model.AuthResponse;
import me.zhyd.oauth.model.AuthUser;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

/**
 * 获取分组信息Api
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@FeignClient(name = FeignName.PERMISSION_SERVER_NAME, fallback = SocialsUserApiFallback.class, path = "/socials")
public interface SocialsUserApi {

    @GetMapping("/list")
    List<SocialsUserVo> getLoginList(@RequestParam("ticket") String ticket);

    @GetMapping("/callback")
    JSONObject binding(@RequestParam("source") String source,
                       @RequestParam(value = "userId", required = false) String userId,
                       @RequestParam(value = "tenantId", required = false) String tenantId,
                       @RequestParam(value = "code", required = false) String code,
                       @RequestParam(value = "state", required = false) String state );

    @GetMapping("/getSocialsUserInfo")
    SocialsUserInfo getSocialsUserInfo(@RequestParam("source") String source, @RequestParam("code") String code, @RequestParam(value = "state", required = false) String state) throws LoginException;

    @GetMapping("/getUserInfo")
    SocialsUserInfo getUserInfo(@RequestParam("source") String source, @RequestParam("uuid") String uuid, @RequestParam(value = "socialName", required = false) String socialName) throws LoginException;

    @GetMapping("/loginbind")
    void loginAutoBinding(@RequestParam("socialType") String socialType,
                                 @RequestParam("socialUnionid") String socialUnionid,
                                 @RequestParam("socialName") String socialName,
                                 @RequestParam("userId") String userId,
                                 @RequestParam(value = "tenantId", required = false) String tenantId );
}
