package scip.base;

import scip.base.entity.LogEntity;
import scip.base.fallback.LogApiFallback;
import scip.permission.model.user.UserLogForm;
import scip.utils.FeignName;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * 调用系统日志Api
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@FeignClient(name = FeignName.SYSTEM_SERVER_NAME, fallback = LogApiFallback.class, path = "/Log")
public interface LogApi {
    /**
     * 写入日志
     *
     * @param userId
     * @param userName
     * @param abstracts
     */
    @PostMapping("/writeLogAsync")
    void writeLogAsync(@RequestParam(value = "dbId", required = false) String dbId, @RequestParam(value = "dbName", required = false) String dbName, @RequestParam(value = "isAssign", required = false) boolean isAssign, @RequestParam(value = "userId", required = false) String userId, @RequestParam(value = "userName", required = false) String userName, @RequestParam("account") String account, @RequestParam(value = "abstracts", required = false) String abstracts);

    /**
     * 写入请求日志
     */
    @PostMapping("/writeLogRequest")
    void writeLogRequest(@RequestBody LogEntity logEntity);

    /**
     * 获取系统日志列表
     *
     * @param userLogForm
     * @return
     */
    @PostMapping("/getList")
    List<LogEntity> getList(@RequestBody UserLogForm userLogForm);
}
