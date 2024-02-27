package scip.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import scip.TenantEntity;
import scip.TenantLinkEntity;
import scip.database.util.DataSourceUtil;
import scip.mapper.TenantMapper;
import scip.model.TenantDeForm;
import scip.model.TenantLinkModel;
import scip.model.TenantPage;
import scip.service.TenantLinkService;
import scip.service.TenantService;
import scip.util.*;
import scip.util.SsoUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
public class TenantServiceImpl extends ServiceImpl<TenantMapper, TenantEntity> implements TenantService {

    @Autowired
    private DataSourceUtil dbValue;

//    @Value("${spring.file}")
//    private String file;
//
//    @Value("${spring.datasource.dbinit}")
//    private String dbinit;

    @Autowired
    private TenantLinkService tenantLinkService;
    @Autowired
    private SsoUtil ssoUtil;

    @Override
    public List<TenantEntity> getList(TenantPage tenantPage) {
        QueryWrapper<TenantEntity> queryWrapper = new QueryWrapper<>();
        String startTime = tenantPage.getStartTime() != null ? tenantPage.getStartTime() : null;
        String endTime = tenantPage.getStartTime() != null ? tenantPage.getStartTime() : null;
        //时间范围
        if (StringUtils.isNotEmpty(startTime) && StringUtils.isNotEmpty(endTime)) {
            Date startTimes = DateUtil.stringToDate(DateUtil.daFormat(Long.parseLong(startTime)) + " 00:00:00");
            Date endTimes = DateUtil.stringToDate(DateUtil.daFormat(Long.parseLong(endTime)) + " 23:59:59");
            queryWrapper.lambda().ge(TenantEntity::getExpiresTime, startTimes).le(TenantEntity::getExpiresTime, endTimes);
        }
        //关键字
        if (StringUtils.isNotEmpty(tenantPage.getKeyword())) {
            queryWrapper.lambda().and(
                    t -> t.like(TenantEntity::getFullName, tenantPage.getKeyword())
                            .or().like(TenantEntity::getEnCode, tenantPage.getKeyword())
                            .or().like(TenantEntity::getComPanyName, tenantPage.getKeyword())
            );
        }
        queryWrapper.lambda().orderByDesc(TenantEntity::getCreatorTime);
        Page<TenantEntity> page = new Page<>(tenantPage.getCurrentPage(), tenantPage.getPageSize());
        IPage<TenantEntity> iPage = this.page(page, queryWrapper);
        return tenantPage.setData(iPage.getRecords(), iPage.getTotal());
    }

    @Override
    public TenantEntity getInfo(String id) {
        QueryWrapper<TenantEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(TenantEntity::getId, id);
        return this.getOne(queryWrapper);
    }

    @Override
    public TenantEntity getInfoByEnCode(String encode) {
        QueryWrapper<TenantEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(TenantEntity::getEnCode, encode);
        return this.getOne(queryWrapper);
    }

    @Override
    @Transactional
    public void create(TenantEntity entity, List<TenantLinkModel> linkList) {
        entity.setExpiresTime(DateUtil.dateAddDays(null, 30));
        entity.setCreatorTime(new Date());
        entity.setId(RandomUtil.uuId());
        for (TenantLinkModel model : linkList) {
            TenantLinkEntity linkEntity = JsonUtil.getJsonToBean(model, TenantLinkEntity.class);
            linkEntity.setTenantId(entity.getId());
            tenantLinkService.create(linkEntity);
        }
        this.save(entity);
    }

    @Override
    @Transactional
    public boolean update(String id, TenantEntity entity, List<TenantLinkModel> linkList) {
        entity.setId(id);
        // 得到租户数据源配置
        List<TenantLinkEntity> list = tenantLinkService.queryList(id);
        if (list.size() > 0) {
            // 删除已有的数据连接
            tenantLinkService.deleteByTenantId(id);
        }
        for (TenantLinkModel model : linkList) {
            TenantLinkEntity linkEntity = JsonUtil.getJsonToBean(model, TenantLinkEntity.class);
            linkEntity.setTenantId(id);
            tenantLinkService.create(linkEntity);
        }
        return this.updateById(entity);
    }

    @Override
    public boolean createDb(String dbName) {
//        boolean flag = CreateDataUtil.createData(dbValue, dbinit, dbName,file,ssoUtil,null);
        return false;
    }
    @Override
    public boolean createDb(String dbName, String tenantId) {
//        boolean flag = CreateDataUtil.createData(dbValue, dbinit, dbName,file,ssoUtil,tenantId);
        return false;
    }

    @Override
    public boolean createColumnDb(String dbName,String tenantId) {
//        boolean flag = CreateDataUtil.createColumnData(dbValue, dbinit, dbName,ssoUtil,tenantId);
        return false;
    }

    @Override
    public void deleteColumnData(TenantEntity entity, TenantDeForm deForm) {
//        if (entity != null) {
//            if ("1".equals(String.valueOf(deForm))) {
//                CreateDataUtil.deleteColumnData(dbValue, entity.getDbName());
//            }
//            this.removeById(entity.getId());
//        }
    }

    @Override
    public void delete(TenantEntity entity, TenantDeForm deForm) {
//        if (entity != null) {
//            if ("1".equals(String.valueOf(deForm))) {
//                CreateDataUtil.deleteDatabase(dbValue, entity.getDbName());
//            }
//            this.removeById(entity.getId());
//        }
    }
}
