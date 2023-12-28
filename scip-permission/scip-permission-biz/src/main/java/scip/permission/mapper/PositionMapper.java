package scip.permission.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import scip.permission.entity.PositionEntity;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 岗位信息
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
public interface PositionMapper extends BaseMapper<PositionEntity> {

    /**
     * 通过组织id获取用户信息
     *
     * @param orgId
     * @param orgIdList
     * @return
     */
    List<String> query(@Param("orgId") String orgId, @Param("orgIdList") List<String> orgIdList, @Param("keyword") String keyword);

}
