package scip.base.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import scip.base.entity.SystemEntity;
import scip.base.mapper.SystemMapper;
import scip.base.model.systemconfig.PaginationSystem;
import scip.base.service.ModuleService;
import scip.base.service.SystemService;
import scip.util.RandomUtil;
import scip.util.StringUtil;
import scip.util.UserProvider;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 系统
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Service
public class SystemServiceImpl extends ServiceImpl<SystemMapper, SystemEntity> implements SystemService {

    @Autowired
    private UserProvider userProvider;
    @Autowired
    private ModuleService moduleService;

    @Override
    public List<SystemEntity> getList(String keyword, Boolean filterEnableMark) {
        QueryWrapper<SystemEntity> queryWrapper = new QueryWrapper<>();
        if (StringUtil.isNotEmpty(keyword)) {
            queryWrapper.lambda().and(t ->
                    t.like(SystemEntity::getFullName, keyword).or().like(SystemEntity::getEnCode, keyword)
            );
        }
        if (filterEnableMark) {
            queryWrapper.lambda().eq(SystemEntity::getEnabledMark, 1);
        }
        queryWrapper.lambda().orderByAsc(SystemEntity::getSortCode).orderByDesc(SystemEntity::getCreatorTime);
        return this.list(queryWrapper);
    }
    private void queryWrapperBySystem(QueryWrapper<SystemEntity> queryWrapper,String keyword, Boolean filterEnableMark){
        if (filterEnableMark) {
            queryWrapper.lambda().eq(SystemEntity::getEnabledMark, 1);
        }
        if (StringUtil.isNotEmpty(keyword)) {
            queryWrapper.lambda().and(t ->
                    t.like(SystemEntity::getFullName, keyword).or().like(SystemEntity::getEnCode, keyword)
            );
        }

        queryWrapper.lambda().orderByAsc(SystemEntity::getSortCode).orderByDesc(SystemEntity::getCreatorTime);
    }

    @Override
    public List<SystemEntity> getListByPage(PaginationSystem pagination, Boolean filterEnableMark) {
        QueryWrapper<SystemEntity> queryWrapper = new QueryWrapper<>();
        queryWrapperBySystem(queryWrapper,pagination.getKeyword(),filterEnableMark);
        //添加分页
        Page<SystemEntity> page = new Page<>(pagination.getCurrentPage(), pagination.getPageSize());
        IPage<SystemEntity> iPage = this.page(page, queryWrapper);
        return pagination.setData(iPage.getRecords(), iPage.getTotal());
    }

    @Override
    public SystemEntity getInfo(String id) {
        QueryWrapper<SystemEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(SystemEntity::getId, id);
        return this.getOne(queryWrapper);
    }

    @Override
    public SystemEntity getInfoByInterfaceId(String interfaceoauthId) {
        QueryWrapper<SystemEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(SystemEntity::getInterfaceoauthId, interfaceoauthId);
        return this.getOne(queryWrapper);
    }

    @Override
    public Boolean isExistFullName(String id, String fullName) {
        QueryWrapper<SystemEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(SystemEntity::getFullName, fullName);
        if (StringUtil.isNotEmpty(id)) {
            queryWrapper.lambda().ne(SystemEntity::getId, id);
        }
        return this.count(queryWrapper) > 0;
    }

    @Override
    public Boolean isExistEnCode(String id, String enCode) {
        QueryWrapper<SystemEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(SystemEntity::getEnCode, enCode);
        if (StringUtil.isNotEmpty(id)) {
            queryWrapper.lambda().ne(SystemEntity::getId, id);
        }
        return this.count(queryWrapper) > 0;
    }

    @Override
    @Transactional
    public Boolean create(SystemEntity entity) {
        entity.setId(RandomUtil.uuId());
        entity.setIsMain(0);
        entity.setCreatorUserId(userProvider.get().getUserId());
        entity.setCreatorTime(new Date());
        return this.save(entity);
    }

    @Override
    @Transactional
    public Boolean update(String id, SystemEntity entity) {
        entity.setId(id);
        entity.setLastModifyUserId(userProvider.get().getUserId());
        entity.setLastModifyTime(new Date());
        return this.updateById(entity);
    }

    @Override
    @Transactional
    public Boolean delete(String id) {
        moduleService.deleteBySystemId(id);
        return this.removeById(id);
    }

    @Override
    public List<SystemEntity> getListByIds(List<String> list) {
        List<SystemEntity> systemList = new ArrayList<>(16);
        if (list.size() > 0) {
            list.forEach(t -> {
                QueryWrapper<SystemEntity> queryWrapper = new QueryWrapper<>();
                queryWrapper.lambda().eq(SystemEntity::getId, t);
                queryWrapper.lambda().orderByAsc(SystemEntity::getSortCode).orderByDesc(SystemEntity::getCreatorTime);
                SystemEntity one = this.getOne(queryWrapper);
                if (one != null) {
                    systemList.add(one);
                }
            });
        }
        return systemList;
    }

    @Override
    public SystemEntity getMainSystem() {
        QueryWrapper<SystemEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(SystemEntity::getIsMain, 1);
        List<SystemEntity> list = this.list(queryWrapper);
        if (list.size() > 0) {
            return list.get(0);
        }
        List<SystemEntity> list1 = getList(null, true);
        if (list1.size() > 0) {
            return list1.get(0);
        }
        return new SystemEntity();
    }

    @Override
    public List<SystemEntity> getMainSys(List<String> systemIds) {
        if (systemIds.size() == 0) {
            return new ArrayList<>();
        }
        QueryWrapper<SystemEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().in(SystemEntity::getId, systemIds);
        queryWrapper.lambda().eq(SystemEntity::getIsMain, 1);
        return this.list(queryWrapper);
    }

}
