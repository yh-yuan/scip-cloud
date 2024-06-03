package scip.base.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import scip.base.entity.SysConfigEntity;
import scip.base.ZY.dto.PermissionRedisModel;

import java.util.List;


/**
 * 系统配置
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
public interface SysconfigMapper extends BaseMapper<SysConfigEntity> {

    int deleteFig(String tenantId);

    int deleteMpFig(String tenantId);

    int deleteQyhFig(String tenantId);

    List<PermissionRedisModel> queryPermission();

}
