package scip.permission.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import scip.permission.entity.UserEntity;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;


/**
 * 用户信息
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 */
public interface UserMapper extends BaseMapper<UserEntity> {

    /**
     * 获取用户id
     *
     * @return
     */
    List<String> getListId();

    /**
     * 通过组织id获取用户信息
     *
     * @param orgId
     * @param orgIdList
     * @return
     */
    List<String> query(@Param("orgId") String orgId, @Param("orgIdList") List<String> orgIdList, @Param("account") String account);

    /**
     * 通过组织id获取用户信息
     *
     * @param orgId
     * @param orgIdList
     * @param account
     * @return
     */
    List<String> queryPostgre(@Param("orgId") String orgId, @Param("orgIdList") List<String> orgIdList, @Param("account") String account);

    /**
     * 通过组织id获取用户信息(SQLServer)
     *
     * @param orgId
     * @param orgIdList
     * @return
     */
    List<String> queryKingbase(@Param("orgId") String orgId, @Param("orgIdList") List<String> orgIdList, @Param("account") String account, @Param("dbSchema") String dbSchema);

    /**
     * 通过组织id获取用户信息(SQLServer)
     *
     * @param orgId
     * @param orgIdList
     * @return
     */
    List<String> queryOracle(@Param("orgId") String orgId, @Param("orgIdList") List<String> orgIdList, @Param("account") String account);

    /**
     * 通过组织id获取用户信息(SQLServer)
     *
     * @param orgId
     * @param orgIdList
     * @return
     */
    List<String> queryDm(@Param("orgId") String orgId, @Param("orgIdList") List<String> orgIdList, @Param("account") String account, @Param("dbSchema") String dbSchema);

    List<String> selectResourseIdsByModuleIdIn(@Param("moduleIds") Collection<String> moduleIds);

    List<String> queryForRole(@Param("orgId") String orgId, @Param("orgIdList") List<String> orgIdList, @Param("account") String account, @Param("roleId") String roleId, @Param("role") String role, @Param("tenantId") String tenantId);

    List<String> queryPostgreForRole(@Param("orgId") String orgId, @Param("orgIdList") List<String> orgIdList, @Param("account") String account, @Param("roleId") String roleId, @Param("role") String role, @Param("tenantId") String tenantId);

    List<String> queryDmForRole(@Param("orgId") String orgId, @Param("orgIdList") List<String> orgIdList, @Param("account") String account, @Param("dbSchema") String dbSchema, @Param("roleId") String roleId, @Param("role") String role, @Param("tenantId") String tenantId);

    List<String> queryOracleForRole(@Param("orgId") String orgId, @Param("orgIdList") List<String> orgIdList, @Param("account") String account, @Param("roleId") String roleId, @Param("role") String role, @Param("tenantId") String tenantId);

    List<String> queryKingbaseForRole(@Param("orgId") String orgId, @Param("orgIdList") List<String> orgIdList, @Param("account") String account, @Param("dbSchema") String dbSchema, @Param("roleId") String roleId, @Param("role") String role, @Param("tenantId") String tenantId);
}
