package scip.permission.service;

import com.baomidou.mybatisplus.extension.service.IService;
import scip.permission.entity.SocialsUserEntity;

import java.util.List;

/**
 * 流程设计
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
public interface SocialsUserService extends IService<SocialsUserEntity> {
    /**
     * 查询用户授权列表
     * @param
     * @return
     * @copyright 上海建科
     *
     */
    List<SocialsUserEntity> getListByUserId(String userId);

    List<SocialsUserEntity> getListByUserId(String userId,String tenantId);

    /**
     * 查询用户授权列表
     * @param
     * @return
     * @copyright 上海建科
     *
     */
    List<SocialsUserEntity> getUserIfnoBySocialIdAndType(String socialId,String socialType);

    /**
     * 查询用户授权列表
     * @param
     * @return
     * @copyright 上海建科
     *
     */
    List<SocialsUserEntity> getListByUserIdAndSource(String userId,String socialType);

    /**
     *  根据第三方账号账号类型和id获取用户第三方绑定信息
     * @param socialId 第三方账号id
     * @return
     */
    SocialsUserEntity getInfoBySocialId(String socialId,String socialType);
}
