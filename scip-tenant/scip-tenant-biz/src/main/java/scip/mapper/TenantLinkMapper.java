package scip.mapper;

import com.baomidou.mybatisplus.annotation.InterceptorIgnore;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import scip.TenantLinkEntity;

/**
 * TenantLinkMapper
 *
 * @author ：scip
 * @version: V3.1.0
 * @copyright scip
 * @date ：2022/4/1 10:43
 */
@InterceptorIgnore(tenantLine = "true", dynamicTableName = "true")
public interface TenantLinkMapper extends BaseMapper<TenantLinkEntity> {
}
