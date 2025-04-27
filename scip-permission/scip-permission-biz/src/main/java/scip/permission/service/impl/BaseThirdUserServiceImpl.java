package scip.permission.service.impl;

import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import scip.permission.entity.BaseThirdUser;
import scip.permission.mapper.BaseThirdUserMapper;
import scip.permission.service.BaseThirdUserService;

@Service
public class BaseThirdUserServiceImpl extends ServiceImpl<BaseThirdUserMapper, BaseThirdUser> implements BaseThirdUserService {

}
