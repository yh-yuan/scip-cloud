package scip.provider.system;

import scip.model.BaseSystemInfo;

/**
 * 使用RPC获取系统配置
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
public interface SysConfigProvider {
    /**
     * 获取系统配置
     * @return
     */
    BaseSystemInfo getSysInfo();

}
