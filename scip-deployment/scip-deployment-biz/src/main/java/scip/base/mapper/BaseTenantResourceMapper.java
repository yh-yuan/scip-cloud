package scip.base.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import scip.base.entity.BaseTenantResource;

/**
* @description 针对表【base_tenant_resource】的数据库操作Mapper
*/
@Mapper
public interface BaseTenantResourceMapper extends BaseMapper<BaseTenantResource> {

    BaseTenantResource selectByPrimaryKey(String id);

}




