package scip.service;

import com.baomidou.mybatisplus.extension.service.IService;
import scip.TenantAccountEntity;
import scip.model.TenantPage;

import java.util.List;

/**
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
public interface TenantAccountService extends IService<TenantAccountEntity> {

    /**
     * 获取列表
     * @param pagination
     * @return
     */
    List<TenantAccountEntity> getList(TenantPage pagination);

    /**
     * 根据id获取该id账户信息
     * @param id
     * @return
     */
    TenantAccountEntity getInfo(String id);

    /**
     * 创建
     * @param entity
     */
    void create(TenantAccountEntity entity);

    /**
     * 更新
     * @param id
     * @param entity
     */
    void update(String id, TenantAccountEntity entity);

    /**
     * 删除
     * @param entity
     */
    void delete(TenantAccountEntity entity);

    /**
     * 根据账号获取账户信息
     * @param account
     * @return
     */
    TenantAccountEntity getInfoByAccount(String account);

}
