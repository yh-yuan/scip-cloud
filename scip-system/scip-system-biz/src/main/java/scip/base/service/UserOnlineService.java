package scip.base.service;


import scip.base.Page;
import scip.base.model.UserOnlineModel;

import java.util.List;

/**
 * 在线用户
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
public interface UserOnlineService {

    /**
     * 列表
     *
     * @return
     */
    List<UserOnlineModel> getList(Page page);

    /**
     * 删除
     *
     * @param tokens 主键值
     */
    void delete(String... tokens);
}
