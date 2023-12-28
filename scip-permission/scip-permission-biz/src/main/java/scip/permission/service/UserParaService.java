package scip.permission.service;

import com.baomidou.mybatisplus.extension.service.IService;
import scip.permission.entity.UserEntity;
import scip.permission.entity.UserPara;

public interface UserParaService extends IService<UserPara> {

    UserEntity findUserIdByParaAccount(String paraAccount);

}
