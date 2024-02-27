package scip.service;

import com.baomidou.mybatisplus.extension.service.IService;
import scip.TenantLogEntity;

/**
 * baseTenantlog
 * 版本： V3.1.0
 * 版权： scip
 * 作者： scip
 * 日期： 2020-12-17 16:43:00
 */
public interface TenantLogService extends IService<TenantLogEntity> {

    TenantLogEntity getInfo(String id);

    void delete(TenantLogEntity entity);

    void create(TenantLogEntity entity);

    boolean update(String id, TenantLogEntity entity);

    void logAsync(String id, String encode);
}
