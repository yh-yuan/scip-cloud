package scip.provider.system.mock;

import scip.model.BaseSystemInfo;
import scip.provider.system.SysConfigProvider;
import lombok.extern.slf4j.Slf4j;

/**
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Slf4j
public class SysConfigProviderMock implements SysConfigProvider {
    @Override
    public BaseSystemInfo getSysInfo() {
        log.error("获取系统信息接口调用失败");
        return null;
    }
}
