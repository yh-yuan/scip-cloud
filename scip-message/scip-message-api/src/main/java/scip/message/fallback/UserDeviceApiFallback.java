package scip.message.fallback;

import scip.message.UserDeviceApi;
import scip.message.entity.UserDeviceEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * 调用系统消息Api降级处理
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Component
public class UserDeviceApiFallback implements UserDeviceApi {


    @Override
    public UserDeviceEntity getInfoByClientId(String id) {
        return null;
    }

    @Override
    public Boolean update(String id, UserDeviceEntity userDeviceEntity) {return false; }

    @Override
    public Boolean create(UserDeviceEntity userDeviceEntity) {return false; }

    @Override
    public void delete(UserDeviceEntity userDeviceEntity) {

    }

}
