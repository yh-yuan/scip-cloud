package scip.permission.service;

import com.baomidou.mybatisplus.extension.service.IService;
import scip.permission.entity.WxUserEntity;

public interface WxUserService extends IService<WxUserEntity> {

    WxUserEntity findWxUserEntityByFWxId(String fWxId);

}
