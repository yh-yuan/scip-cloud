package scip.provider.permission;

import scip.permission.model.authorize.AuthorizeVO;

/**
 * 使用RPC获取权限
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
public interface AuthorizeProvider {
    /**
     * 获取权限（菜单、按钮、列表）
     *
     * @param isCache 是否存在redis
     * @return
     */
    AuthorizeVO getAuthorize(boolean isCache);
}
