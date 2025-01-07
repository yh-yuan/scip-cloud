package scip.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import scip.base.ModuleApi;
import scip.base.UserInfo;
import scip.base.entity.ModuleEntity;
import scip.base.model.module.ModuleModel;
import scip.base.vo.PaginationVO;
import scip.engine.FlowTaskApi;
import scip.engine.entity.FlowTemplateEntity;
import scip.engine.entity.FlowTemplateJsonEntity;
import scip.engine.model.flowengine.FlowAppPageModel;
import scip.engine.model.flowengine.FlowPagination;
import scip.entity.AppDataEntity;
import scip.mapper.AppDataMapper;
import scip.model.AppDataListAllVO;
import scip.model.AppFlowListAllVO;
import scip.model.UserMenuModel;
import scip.permission.AuthorizeApi;
import scip.permission.model.authorize.AuthorizeVO;
import scip.service.AppDataService;
import scip.util.JsonUtil;
import scip.util.RandomUtil;
import scip.util.StringUtil;
import scip.util.UserProvider;
import scip.util.treeutil.SumTree;
import scip.util.treeutil.newtreeutil.TreeDotUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * app常用数据
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Service
public class AppDataServiceImpl extends ServiceImpl<AppDataMapper, AppDataEntity> implements AppDataService {

    @Autowired
    private UserProvider userProvider;
    @Autowired
    private ModuleApi moduleApi;
    @Autowired
    private AuthorizeApi authorizeApi;
    @Autowired
    private FlowTaskApi flowTaskApi;

    @Override
    public List<AppDataEntity> getList(String type) {
        UserInfo userInfo = userProvider.get();
        QueryWrapper<AppDataEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(AppDataEntity::getObjectType, type).eq(AppDataEntity::getCreatorUserId, userInfo.getUserId());
        List<AppDataEntity> list = this.list(queryWrapper);
        list = list.stream().filter(t -> StringUtil.isNotEmpty(t.getSystemId()) && t.getSystemId().equals(userInfo.getSystemId())).collect(Collectors.toList());
        List<String> idAll = list.stream().map(AppDataEntity::getObjectId).collect(Collectors.toList());
        List<FlowTemplateJsonEntity> templateList = flowTaskApi.getMainList(idAll);
        for (int i = 0; i < list.size(); i++) {
            AppDataEntity appDataEntity = list.get(i);
            if ("2".equals(type)) {
                ModuleEntity info = moduleApi.getModuleByList(appDataEntity.getObjectId());
                if (info == null || info.getEnabledMark() == 0) {
                    list.remove(i);
                    i--;
                }
            } else {
                FlowTemplateJsonEntity templateEntity = templateList.stream().filter(t -> t.getTemplateId().equals(appDataEntity.getObjectId())).findFirst().orElse(null);
                if (templateEntity == null) {
                    list.remove(i);
                    i--;
                } else {
                    appDataEntity.setObjectId(templateEntity.getId());
                }
            }
        }
        List<String> objectIdList = new ArrayList<>();
        for (AppDataEntity appDataEntity : list) {
            objectIdList.add(appDataEntity.getObjectId());
        }
        List<ModuleEntity> moduleEntityList = moduleApi.getModuleByIdList(objectIdList);
        Map<String, ModuleEntity> moduleEntityMap = new HashMap<>();
        for (ModuleEntity moduleEntity : moduleEntityList) {
            moduleEntityMap.put(moduleEntity.getId(), moduleEntity);
        }
        for (AppDataEntity appDataEntity : list) {
            String objectData = appDataEntity.getObjectData();
            JSONObject jsonToBean = JsonUtil.getJsonToBean(objectData, JSONObject.class);
            if (!jsonToBean.containsKey("enCode")) {
                jsonToBean.put("enCode", moduleEntityMap.getOrDefault(appDataEntity.getObjectId(), new ModuleEntity()).getEnCode());
            }
            appDataEntity.setObjectData(JSONObject.toJSONString(jsonToBean));
        }
        return list;
    }

    @Override
    public List<AppDataEntity> getList() {
        QueryWrapper<AppDataEntity> queryWrapper = new QueryWrapper<>();
        return this.list(queryWrapper);
    }

    @Override
    public AppDataEntity getInfo(String objectId) {
        UserInfo userInfo = userProvider.get();
        QueryWrapper<AppDataEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(AppDataEntity::getObjectId, objectId)
                .eq(AppDataEntity::getCreatorUserId, userInfo.getUserId())
                .eq(AppDataEntity::getEnabledMark, 1);
        List<AppDataEntity> appDataEntities = this.baseMapper.selectList(queryWrapper);
        if(appDataEntities.size() > 0) {
            return appDataEntities.get(0);
        }
        return null;
    }

    @Override
    public boolean isExistByObjectId(String objectId, String systemId) {
        UserInfo userInfo = userProvider.get();
        QueryWrapper<AppDataEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(AppDataEntity::getObjectId, objectId)
                .eq(AppDataEntity::getCreatorUserId, userInfo.getUserId())
                .eq(AppDataEntity::getSystemId, systemId);
        return this.count(queryWrapper) > 0 ? true : false;
    }

    @Override
    public void create(AppDataEntity entity) {
        UserInfo userInfo = userProvider.get();
        entity.setId(RandomUtil.uuId());
        entity.setCreatorUserId(userInfo.getUserId());
        entity.setCreatorTime(new Date());
        entity.setEnabledMark(1);
        entity.setSystemId(userInfo.getSystemId());
        this.save(entity);
    }

    @Override
    public void delete(AppDataEntity entity) {
        this.removeById(entity.getId());
    }

    @Override
    public void delete(String objectId) {
        QueryWrapper<AppDataEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(AppDataEntity::getObjectId, objectId);
        this.remove(queryWrapper);
    }

    @Override
    public List<AppFlowListAllVO> getFlowList(FlowPagination pagination) {
        List<String> dataList = getList("1").stream().map(AppDataEntity::getObjectId).collect(Collectors.toList());
        List<String> objectId = flowTaskApi.getTemplateJsonList(dataList).stream().map(FlowTemplateJsonEntity::getTemplateId).collect(Collectors.toList());
        FlowAppPageModel pageModel = flowTaskApi.getListAll(pagination);
        List<FlowTemplateEntity> pageList = pageModel.getList();
        PaginationVO paginaModel = pageModel.getPaginationVO();
        List<AppFlowListAllVO> result = new ArrayList<>();
        for (FlowTemplateEntity entity : pageList) {
            AppFlowListAllVO vo = JsonUtil.getJsonToBean(entity, AppFlowListAllVO.class);
            vo.setIsData(objectId.contains(vo.getId()));
            result.add(vo);
        }
        long records = paginaModel.getTotal() != null ? paginaModel.getTotal() : 0;
        return pagination.setData(result, records);
    }

    @Override
    public List<AppDataListAllVO> getDataList(String type) throws Exception {
        List<AppDataEntity> dataList = getList(type);
        AuthorizeVO authorizeModel = authorizeApi.getAuthorize(true);
        List<ModuleModel> buttonList = authorizeModel.getModuleList();
        List<ModuleEntity> menuList = moduleApi.getList().stream().filter(t -> "App".equals(t.getCategory()) && t.getEnabledMark() == 1).collect(Collectors.toList());
        List<UserMenuModel> list = new LinkedList<>();
        for (ModuleEntity module : menuList) {
            boolean count = buttonList.stream().filter(t -> t.getId().equals(module.getId())).count() > 0;
            UserMenuModel userMenuModel = JsonUtil.getJsonToBean(module, UserMenuModel.class);
            if (count) {
                boolean isData = dataList.stream().filter(t -> t.getObjectId().equals(module.getId())).count() > 0;
                userMenuModel.setIsData(isData);
                list.add(userMenuModel);
            }
        }
        List<SumTree<UserMenuModel>> menuAll = TreeDotUtils.convertListToTreeDot(list);
        List<AppDataListAllVO> menuListAll = JsonUtil.getJsonToList(menuAll, AppDataListAllVO.class);
        List<AppDataListAllVO> data = new LinkedList<>();
        for (AppDataListAllVO appMenu : menuListAll) {
            if ("-1".equals(appMenu.getParentId())) {
                data.add(appMenu);
            }
        }
        return data;
    }


}
