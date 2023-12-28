package scip.service;

import scip.model.AppUserInfoVO;
import scip.model.AppUsersVO;

/**
 * app用户信息
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
public interface AppService {

    /**
     * app用户信息
     * @return
     */
    AppUsersVO userInfo();

    /**
     * 通讯录
     * @return
     */
    AppUserInfoVO getInfo(String id);

}
