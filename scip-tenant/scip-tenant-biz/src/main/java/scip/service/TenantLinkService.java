package scip.service;

import com.baomidou.mybatisplus.extension.service.IService;
import scip.TenantLinkEntity;

import java.util.List;

/**
 * baseTenant
 * 版本： V1.0.0
 * 版权： scip
 * 作者： scip
 * 日期： 2020-12-17 16:09:07
 */
public interface TenantLinkService extends IService<TenantLinkEntity> {

    /**
     * 创建租户数据源连接配置
     *
     * @param entity
     * @return
     */
    boolean create(TenantLinkEntity entity);

    /**
     * 通过租户id获取租户数据源连接
     *
     * @param tenantId
     * @return
     */
    List<TenantLinkEntity> queryList(String tenantId);

    /**
     * 删除数据源连接配置
     *
     * @param tenantId
     * @return
     */
    boolean deleteByTenantId(String tenantId);
}
