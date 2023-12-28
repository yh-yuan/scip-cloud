
package scip.message.service;

import com.baomidou.mybatisplus.extension.service.IService;
import scip.message.entity.UserDeviceEntity;

import java.util.List;

/**
 *
 * 消息模板（新）
 * 版本： V3.2.0
 * 版权： scip
 * 作者： scip开发平台组
 * 日期： 2022-08-18
 */
public interface UserDeviceService extends IService<UserDeviceEntity> {

    UserDeviceEntity getInfoByUserId(String userId);

    List<String> getCidList(String userId);

    UserDeviceEntity getInfoByClientId(String clientId);

    void create(UserDeviceEntity entity);

    boolean update(String id, UserDeviceEntity entity);

    void delete(UserDeviceEntity entity);

}
