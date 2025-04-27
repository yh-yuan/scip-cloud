package scip.base.fallback;

import scip.base.LogApi;
import scip.base.entity.LogEntity;
import scip.permission.model.user.UserLogForm;
import scip.util.type.IntegerNumber;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 调用系统日志Api降级处理
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Component
@Slf4j
public class LogApiFallback implements LogApi {

    @Override
    public void writeLogAsync(String dbId, String dbName, boolean isAssign, String userId, String userName, String account, String abstracts) {
        if (dbId.equals(IntegerNumber.ONE) && dbName.equals(IntegerNumber.ONE)){
            log.error("租戶："+dbId+",所属库："+dbName+",用户id："+userId+",用户名："+userName+"写入登陆日志失败");
        } else {
            log.error("写入登陆日志失败");
        }
    }

    @Override
    public void writeLogAsync(String dbId, String dbName, boolean isAssign, String userId, String userName, String account, String abstracts, String authorization) {

    }

    @Override
    public void writeLogRequest(LogEntity logEntity) {

    }

    @Override
    public List<LogEntity> getList(UserLogForm userLogForm) {
        return new ArrayList<>();
    }

    @Override
    public List getListNew(UserLogForm userLogForm) {
        return new ArrayList<>();
    }
}
