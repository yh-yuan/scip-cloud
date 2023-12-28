package scip.permission.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import scip.permission.entity.UserEntity;
import scip.permission.entity.UserPara;
import scip.permission.mapper.UserParaMapper;
import scip.permission.service.UserParaService;
import scip.permission.service.UserService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
public class UserParaServiceImpl extends ServiceImpl<UserParaMapper, UserPara> implements UserParaService {
    @Resource
    private UserService userService;

    @Override
    public UserEntity findUserIdByParaAccount(String paraAccount) {
        LambdaQueryWrapper<UserPara> userParaWrapper = new LambdaQueryWrapper<>();
        userParaWrapper.eq(UserPara::getParaAccount,paraAccount);
        UserPara one = this.getOne(userParaWrapper);
        if(one !=null){
            LambdaQueryWrapper<UserEntity> userWrapper = new LambdaQueryWrapper<>();
            userWrapper.eq(UserEntity::getAccount,one.getLandAccount());
            UserEntity userEntity = userService.getOne(userWrapper);
            return userEntity;
        }
        return null;
    }
}
