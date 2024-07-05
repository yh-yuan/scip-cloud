package scip.base.fallback;

import scip.base.SysConfigApi;
import scip.base.entity.InterfaceOauthEntity;
import scip.base.entity.SysConfigEntity;
import scip.model.BaseSystemInfo;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 调用系统配置Api降级处理
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Component
public class SysConfigApiFallback implements SysConfigApi {

    @Override
    public BaseSystemInfo getSysInfo(String tenantId, String dbName, boolean isAssign) {
        return new BaseSystemInfo();
    }

    @Override
    public BaseSystemInfo getSysConfigInfo() {
        return new BaseSystemInfo();
    }

    @Override
    public List<SysConfigEntity> getSysConfigInfoByType(String type, String tenantId, String dbName, boolean isAssign) {
        return null;
    }

    @Override
    public List<InterfaceOauthEntity> getListByIds() {
        return null;
    }
}
