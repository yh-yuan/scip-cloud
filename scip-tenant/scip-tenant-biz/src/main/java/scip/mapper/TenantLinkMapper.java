package scip.mapper;

import com.baomidou.mybatisplus.annotation.InterceptorIgnore;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import scip.TenantLinkEntity;

/**
 * TenantLinkMapper
 *
 * @author ：scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@InterceptorIgnore(tenantLine = "true", dynamicTableName = "true")
public interface TenantLinkMapper extends BaseMapper<TenantLinkEntity> {
}
