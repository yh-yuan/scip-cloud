package scip.service;

import com.baomidou.mybatisplus.extension.service.IService;
import scip.model.TenantSocialsEntity;

import java.util.List;

/**
 * baseTenant
 * 版本： V3.1.0
 * 版权： scip
 * 作者： scip
 * 日期： 2020-12-17 16:09:07
 */
public interface TenantSocialsService extends IService<TenantSocialsEntity> {

    /**
     * 查询用户授权列表
     *
     * @param
     * @return
     * @copyright scip
     * @date 2022/7/14
     */
    List<TenantSocialsEntity> getByUserIdAndTenantIdAndType(String userId, String tenantId, String socialType);

    /**
     * 根据第三方账号查询授权
     *
     * @param
     * @return
     * @copyright scip
     * @date 2022/7/14
     */
    List<TenantSocialsEntity> getBySocialsId(String socialsId);
}
