package scip.base;

import org.springframework.web.bind.annotation.*;
import scip.base.entity.LogEntity;
import scip.base.fallback.LogApiFallback;
import scip.permission.model.user.UserLogForm;
import scip.utils.FeignName;
import org.springframework.cloud.openfeign.FeignClient;

import java.util.List;

/**
 * 调用系统日志Api
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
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
     * 写入日志 - 带权限
     *
     * @param dbId
     * @param dbName
     * @param isAssign
     * @param userId
     * @param userName
     * @param account
     * @param abstracts
     * @param Authorization
     */
    @PostMapping("/writeLogAsync")
    void writeLogAsync(@RequestParam(value = "dbId", required = false) String dbId, @RequestParam(value = "dbName", required = false) String dbName, @RequestParam(value = "isAssign", required = false) boolean isAssign, @RequestParam(value = "userId", required = false) String userId, @RequestParam(value = "userName", required = false) String userName, @RequestParam("account") String account, @RequestParam(value = "abstracts", required = false) String abstracts, @RequestHeader("Authorization") String Authorization);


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

    /**
     * 从es获取自己的登陆日志和请求日志
     */
    @PostMapping("/getListNew")
    List getListNew(@RequestBody UserLogForm userLogForm);
}
