package scip.message.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import scip.message.entity.WechatUserEntity;
import scip.message.mapper.WechatUserMapper;
import scip.message.service.WechatUserService;
import scip.util.UserProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 消息模板（新）
 * 版本： V3.2.0
 * 版权： scip
 * 作者： scip开发平台组
 * 日期： 2022-08-18
 */
@Service
public class WechatUserServiceImpl extends ServiceImpl<WechatUserMapper, WechatUserEntity> implements WechatUserService {



    @Autowired
    private UserProvider userProvider;


    @Override
    public WechatUserEntity getInfoByGzhId(String userId,String gzhId){
        QueryWrapper<WechatUserEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(WechatUserEntity::getUserId,userId);
        queryWrapper.lambda().eq(WechatUserEntity::getGzhId,gzhId);
        queryWrapper.lambda().eq(WechatUserEntity::getCloseMark,1);
        return this.getOne(queryWrapper);
    }

    @Override
    public void create(WechatUserEntity entity) {
        this.save(entity);
    }

    @Override
    public boolean update(String id, WechatUserEntity entity) {
        entity.setId(id);
        return this.updateById(entity);
    }

    @Override
    public void delete(WechatUserEntity entity) {
        if (entity != null) {
            this.removeById(entity.getId());
        }
    }

}