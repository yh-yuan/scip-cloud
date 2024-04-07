package scip.permission.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import scip.permission.entity.TenantInfoEntity;

import java.util.List;


/**
 * 租户信息
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 */
public interface TenantInfoMapper extends BaseMapper<TenantInfoEntity> {

    /**
     * 获取用户id
     *
     * @return
     */
    List<String> getListId();

    /**
     * 通过租户id获取租户信息
     *
     * @param fId
     * @return
     */
    TenantInfoEntity queryTenantInfo(@Param("fId") String fId);

}
