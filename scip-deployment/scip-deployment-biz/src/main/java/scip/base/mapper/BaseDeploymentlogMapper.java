package scip.base.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import scip.base.entity.BaseDeploymentlog;

/**
* @description 针对表【base_deploymentlog(热部署日志)】的数据库操作Mapper
*/
@Mapper
public interface BaseDeploymentlogMapper extends BaseMapper<BaseDeploymentlog> {

}




