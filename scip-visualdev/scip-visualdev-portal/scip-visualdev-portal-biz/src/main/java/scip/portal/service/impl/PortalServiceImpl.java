package scip.portal.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import scip.base.DictionaryDataApi;
import scip.base.UserInfo;
import scip.base.entity.DictionaryDataEntity;
import scip.permission.AuthorizeApi;
import scip.permission.UserApi;
import scip.permission.entity.AuthorizeEntity;
import scip.portal.model.PortalSelectModel;
import scip.portal.mapper.PortalMapper;
import scip.portal.service.PortalService;
import scip.portal.model.PortalPagination;
import scip.portal.entity.PortalEntity;
import scip.util.*;
import scip.util.enums.DictionaryDataEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 可视化开发功能表
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Service
public class PortalServiceImpl extends ServiceImpl<PortalMapper, PortalEntity> implements PortalService {

    @Autowired
    private UserApi usersApi;
    @Autowired
    private AuthorizeApi authorizeApi;
    @Autowired
    private DictionaryDataApi dictionaryDataApi;
    @Autowired
    private PortalService portalService;
    @Autowired
    private UserProvider userProvider;

    @Override
    public List<PortalEntity> getList(PortalPagination portalPagination) {
        // 定义变量判断是否需要使用修改时间倒序
        boolean flag = false;
        QueryWrapper<PortalEntity> queryWrapper = new QueryWrapper<>();
        if (!StringUtil.isEmpty(portalPagination.getKeyword())) {
            flag = true;
            queryWrapper.lambda().like(PortalEntity::getFullName, portalPagination.getKeyword());
        }
        if (StringUtil.isNotEmpty(portalPagination.getCategory())){
            flag = true;
            queryWrapper.lambda().eq(PortalEntity::getCategory, portalPagination.getCategory());
        }
        queryWrapper.lambda().orderByAsc(PortalEntity::getSortCode).orderByDesc(PortalEntity::getCreatorTime);
        if (flag) {
            queryWrapper.lambda().orderByDesc(PortalEntity::getLastModifyTime);
        }
        Page<PortalEntity> page = new Page<>(portalPagination.getCurrentPage(), portalPagination.getPageSize());
        IPage<PortalEntity> userPage = this.page(page, queryWrapper);
        return portalPagination.setData(userPage.getRecords(), page.getTotal());
    }


    @Override
    public List<PortalEntity> getList() {
        QueryWrapper<PortalEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().orderByAsc(PortalEntity::getSortCode).orderByDesc(PortalEntity::getCreatorTime);
        return this.list(queryWrapper);
    }

    @Override
    public List<PortalEntity> getListAll(String enabledMark) {
        QueryWrapper<PortalEntity> queryWrapper = new QueryWrapper<>();
        // postgreSQL数字类型不能使用String
        queryWrapper.lambda().eq(PortalEntity::getEnabledMark, Integer.parseInt(enabledMark));
        queryWrapper.lambda().orderByAsc(PortalEntity::getSortCode).orderByDesc(PortalEntity::getCreatorTime);
        return this.list(queryWrapper);
    }

    @Override
    public PortalEntity getInfo(String id) {
        QueryWrapper<PortalEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(PortalEntity::getId, id);
        return this.getOne(queryWrapper);
    }

    @Override
    public void create(PortalEntity entity) {
        if (StringUtil.isEmpty(entity.getId())){
            entity.setId(RandomUtil.uuId());
        }
        this.save(entity);
    }

    @Override
    public boolean update(String id, PortalEntity entity) {
        entity.setId(id);
        entity.setLastModifyTime(DateUtil.getNowDate());
        return this.updateById(entity);
    }

    @Override
    public void delete(PortalEntity entity) {
        if (entity != null) {
            this.removeById(entity.getId());
        }
    }

    @Override
    public List<PortalSelectModel> getList(String type) {
        List<PortalEntity> list = portalService.getListAll("1");
        UserInfo userInfo = userProvider.get();
        if ("1".equals(type) && userInfo.getIsAdministrator() != true) {
            if (userInfo != null) {
                List<String> roleIds = userInfo.getRoleIds();
                List<String> itemIds = new ArrayList<>();
                Set<String> set = new HashSet<>(16);
                List<PortalEntity> newPortalList = new ArrayList<>();
                for (String ids : roleIds) {
                    List<AuthorizeEntity> authorizeEntityList = authorizeApi.getListByObjectId(ids,"portal");
                    for (AuthorizeEntity authorizeEntity : authorizeEntityList) {
                        itemIds.add(authorizeEntity.getItemId());
                    }
                }
                set.addAll(itemIds);
                for (PortalEntity entity : list) {
                    for (String iid : set) {
                        if (iid.equals(entity.getId())) {
                            newPortalList.add(entity);
                        }
                    }
                }
                list = newPortalList;
            } else {
                list = new ArrayList<>();
            }
        }
        List<PortalSelectModel> modelList = JsonUtil.getJsonToList(list, PortalSelectModel.class);
        // 外层菜单排序取数据字典
        List<DictionaryDataEntity> entityList = dictionaryDataApi.getListByTypeDataCode(DictionaryDataEnum.VISUALDEV_PORTAL.getDictionaryTypeId()).getData();
        for (DictionaryDataEntity dataEntity : entityList) {
            // 当前分类下不含有数据则不显示
            List<PortalEntity> num = list.stream().filter(t -> dataEntity.getId().equals(t.getCategory())).collect(Collectors.toList());
            if (num.size() <= 0) {
                continue;
            }
            PortalSelectModel model = new PortalSelectModel();
            model.setId(dataEntity.getId());
            model.setFullName(dataEntity.getFullName());
            model.setParentId("0");
            if (!modelList.contains(model)) {
                modelList.add(model);
            }
        }
        return modelList;
    }


}
