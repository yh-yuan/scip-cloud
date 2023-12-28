package scip.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import scip.TenantLogEntity;
import scip.mapper.TenantLogMapper;
import scip.service.TenantLogService;
import scip.util.IpUtil;
import scip.util.RandomUtil;
import scip.util.ServletUtil;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * baseTenantlog
 * 版本： V1.0.0
 * 版权： scip
 * 作者： scip
 * 日期： 2020-12-17 16:43:00
 */
@Service
public class TenantLogServiceImpl extends ServiceImpl<TenantLogMapper, TenantLogEntity> implements TenantLogService {

    @Override
    public TenantLogEntity getInfo(String id) {
        QueryWrapper<TenantLogEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(TenantLogEntity::getId, id);
        return this.getOne(queryWrapper);
    }

    @Override
    public void create(TenantLogEntity entity) {
        entity.setId(RandomUtil.uuId());
        this.save(entity);
    }

    @Override
    public boolean update(String id, TenantLogEntity entity) {
        entity.setId(id);
        return this.updateById(entity);
    }

    @Override
    public void delete(TenantLogEntity entity) {
        if (entity != null) {
            this.removeById(entity.getId());
        }
    }

    @Override
    public void logAsync(String id, String encode) {
        TenantLogEntity entity = new TenantLogEntity();
        entity.setId(RandomUtil.uuId());
        entity.setLoginIpaddress(IpUtil.getIpAddr());
        entity.setTenantId(id);
        entity.setLoginAccount(encode);
        entity.setLoginIpaddressName(IpUtil.getIpCity(IpUtil.getIpAddr()));
        entity.setLoginTime(new Date());
        entity.setDescriPtion("java:"+ ServletUtil.getUserAgent());
        this.save(entity);
    }
}
