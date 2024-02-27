package scip.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import scip.TenantLinkEntity;
import scip.mapper.TenantLinkMapper;
import scip.service.TenantLinkService;
import scip.util.RandomUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * baseTenant
 * 版本： V3.1.0
 * 版权： scip
 * 作者： scip
 * 日期： 2020-12-17 16:09:07
 */
@Service
@Slf4j
public class TenantLinkServiceImpl extends ServiceImpl<TenantLinkMapper, TenantLinkEntity> implements TenantLinkService {

    @Override
    public boolean create(TenantLinkEntity entity) {
        entity.setId(RandomUtil.uuId());
        entity.setCreatorTime(new Date());
        return this.save(entity);
    }

    @Override
    public List<TenantLinkEntity> queryList(String tenantId) {
        QueryWrapper<TenantLinkEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(TenantLinkEntity::getTenantId, tenantId);
        return this.list(queryWrapper);
    }

    @Override
    public boolean deleteByTenantId(String tenantId) {
        QueryWrapper<TenantLinkEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(TenantLinkEntity::getTenantId, tenantId);
        return this.remove(queryWrapper);
    }
}
