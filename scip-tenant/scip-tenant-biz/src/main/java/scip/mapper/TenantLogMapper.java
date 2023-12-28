package scip.mapper;


import com.baomidou.mybatisplus.annotation.InterceptorIgnore;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import scip.TenantLogEntity;

/**
 *
 * baseTenantlog
 * 版本： V1.0.0
 * 版权： scip
 * 作者： scip
 * 日期： 2020-12-17 16:43:00
 */
@InterceptorIgnore(tenantLine = "true", dynamicTableName = "true")
public interface TenantLogMapper extends BaseMapper<TenantLogEntity> {

}
