package scip.permission.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import scip.permission.entity.WxUserEntity;
import scip.permission.mapper.WxUserMapper;
import scip.permission.service.WxUserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(isolation = Isolation.DEFAULT, propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
public class WxUserServiceImpl extends ServiceImpl<WxUserMapper, WxUserEntity> implements WxUserService {


    @Override
    public WxUserEntity findWxUserEntityByFWxId(String fWxId) {
        QueryWrapper<WxUserEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(WxUserEntity::getFWxId, fWxId);
        return this.baseMapper.selectOne(queryWrapper);
    }
}
