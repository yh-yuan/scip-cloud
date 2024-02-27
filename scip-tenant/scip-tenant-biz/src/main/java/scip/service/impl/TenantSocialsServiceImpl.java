package scip.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import scip.mapper.TenantSocialsMapper;
import scip.model.TenantSocialsEntity;
import scip.service.TenantSocialsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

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
public class TenantSocialsServiceImpl extends ServiceImpl<TenantSocialsMapper, TenantSocialsEntity> implements TenantSocialsService {


    @Override
    public List<TenantSocialsEntity> getByUserIdAndTenantIdAndType(String userId, String tenantId, String socialType) {
        QueryWrapper<TenantSocialsEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(TenantSocialsEntity::getUserId, userId);
        queryWrapper.lambda().eq(TenantSocialsEntity::getTenantId, tenantId);
        queryWrapper.lambda().eq(TenantSocialsEntity::getSocialType, socialType);
        return this.list(queryWrapper);
    }

    @Override
    public List<TenantSocialsEntity> getBySocialsId(String socialsId) {
        QueryWrapper<TenantSocialsEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(TenantSocialsEntity::getSocialId, socialsId);
        return this.list(queryWrapper);
    }
}
