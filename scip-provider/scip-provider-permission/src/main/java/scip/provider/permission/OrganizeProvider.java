package scip.provider.permission;

import scip.permission.entity.OrganizeEntity;

import java.util.List;

/**
 * 使用RPC调用组织
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
public interface OrganizeProvider {

    /**
     * 通过Id获取组织信息
     * @param id
     * @return
     */
    OrganizeEntity organizeById(String id);

    /**
     * 列表
     *
     * @return
     */
    List<OrganizeEntity> getList();

}
