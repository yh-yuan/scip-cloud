package scip.base.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import scip.base.entity.BaseDeploymentsublog;

/**
* @description 针对表【base_deploymentsublog(热部署日志详情)】的数据库操作Mapper
*/
@Mapper
public interface BaseDeploymentsublogMapper extends BaseMapper<BaseDeploymentsublog> {

    public int insertDeploymentsublog(BaseDeploymentsublog baseDeploymentsublog);

}




