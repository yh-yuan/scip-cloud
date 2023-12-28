package scip.provider.permission;

import scip.permission.entity.PositionEntity;

/**
 * 岗位
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
public interface PositionProvider {
    /**
     * 信息
     *
     * @param id 主键值
     * @return
     */
    PositionEntity getInfo(String id);
}
