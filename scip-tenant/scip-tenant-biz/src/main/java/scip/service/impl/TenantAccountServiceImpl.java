package scip.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import scip.TenantAccountEntity;
import scip.mapper.TenantAccountMapper;
import scip.model.TenantPage;
import scip.service.TenantAccountService;
import scip.util.DateUtil;
import scip.util.Md5Util;
import scip.util.RandomUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Service
public class TenantAccountServiceImpl extends ServiceImpl<TenantAccountMapper, TenantAccountEntity> implements TenantAccountService {


    @Override
    public List<TenantAccountEntity> getList(TenantPage pagination){
        QueryWrapper<TenantAccountEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().ne(TenantAccountEntity::getAccount,"admin");
        if(StringUtils.isNotEmpty(pagination.getKeyword())){
            queryWrapper.lambda().and(
                    t -> t.like(TenantAccountEntity::getAccount, pagination.getKeyword())
                    .or().like(TenantAccountEntity::getRealname, pagination.getKeyword())
            );
        }
        Page<TenantAccountEntity> page = new Page<>(pagination.getCurrentPage(), pagination.getPageSize());
        IPage<TenantAccountEntity> userPage = this.page(page, queryWrapper);
        return pagination.setData(userPage.getRecords(), page.getTotal());
    }

    @Override
    public TenantAccountEntity getInfo(String id){
        QueryWrapper<TenantAccountEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(TenantAccountEntity::getId, id);
        return this.getOne(queryWrapper);
    }

    @Override
    @Transactional
    public void create(TenantAccountEntity entity){
        entity.setId(RandomUtil.uuId());
        entity.setCreatortime(DateUtil.getNowDate());
        entity.setPassword(Md5Util.getStringMd5("e10adc3949ba59abbe56e057f20f883e"));
        entity.setEnabledmark(1);
        this.save(entity);
    }

    @Override
    @Transactional
    public void update(String id, TenantAccountEntity entity){
        entity.setId(id);
        entity.setLastmodifytime(DateUtil.getNowDate());
        this.updateById(entity);
    }

    @Override
    public void delete(TenantAccountEntity entity) {
        if (entity != null) {
            this.removeById(entity.getId());
        }
    }

    @Override
    public TenantAccountEntity getInfoByAccount(String account){
        QueryWrapper<TenantAccountEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(TenantAccountEntity::getAccount, account);
        return this.getOne(queryWrapper);
    }
}
