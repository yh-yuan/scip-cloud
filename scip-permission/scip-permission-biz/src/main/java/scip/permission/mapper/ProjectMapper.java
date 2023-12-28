package scip.permission.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import scip.permission.entity.ProjectEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ProjectMapper extends BaseMapper<ProjectEntity> {

    List<ProjectEntity> query(@Param("iFlag") Boolean iFlag);

    ProjectEntity selectOneByProjectCode(@Param("projectCode")String projectCode);


}
