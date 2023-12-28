package scip.mapper;


import com.baomidou.mybatisplus.annotation.InterceptorIgnore;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import scip.TenantAccountEntity;

/**
 *
 * base_account
 * 版本： V3.2.0
 * 版权： scip
 * 作者： scip
 * 日期： 2021-09-18
 */
@InterceptorIgnore(tenantLine = "true", dynamicTableName = "true")
public interface TenantAccountMapper extends BaseMapper<TenantAccountEntity> {

}
