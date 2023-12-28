package scip.provider.system;

import scip.base.entity.LogEntity;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 日志
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
public interface LogProvider {
    /**
     * 写入日志
     *
     * @param userId    用户Id
     * @param userName  用户名称
     * @param abstracts 摘要
     */
    void writeLogAsync(String dbId, String dbName, boolean isAssign, String userId, String userName, String account, String abstracts);

    /**
     * 写入请求日志
     * @param logEntity
     */
    void writeLogRequest(@RequestBody LogEntity logEntity);

}
