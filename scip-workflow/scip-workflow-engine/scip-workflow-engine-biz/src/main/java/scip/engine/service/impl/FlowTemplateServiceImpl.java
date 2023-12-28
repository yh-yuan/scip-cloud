package scip.engine.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.druid.util.StringUtils;
import com.baomidou.dynamic.datasource.annotation.DSTransactional;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import scip.engine.entity.FlowEngineVisibleEntity;
import scip.engine.entity.FlowTaskEntity;
import scip.engine.entity.FlowTemplateEntity;
import scip.engine.entity.FlowTemplateJsonEntity;
import scip.engine.model.flowdelegate.FlowDelegateStartPagination;
import scip.engine.model.flowengine.FlowPagination;
import scip.engine.model.flowengine.PaginationFlowEngine;
import scip.engine.model.flowengine.shuntjson.childnode.ChildNode;
import scip.engine.model.flowengine.shuntjson.childnode.Properties;
import scip.engine.model.flowengine.shuntjson.nodejson.ChildNodeList;
import scip.engine.model.flowengine.shuntjson.nodejson.ConditionList;
import scip.engine.model.flowtemplate.FlowExportModel;
import scip.engine.model.flowtemplate.FlowTemplatVO;
import scip.engine.model.flowtemplate.FlowTemplateListVO;
import scip.engine.util.FlowJsonUtil;
import scip.engine.util.ServiceAllUtil;
import scip.base.UserInfo;
import scip.base.entity.DictionaryDataEntity;
import scip.constant.MsgCode;
import scip.engine.mapper.FlowTemplateMapper;
import scip.engine.service.FlowEngineVisibleService;
import scip.engine.service.FlowTaskService;
import scip.engine.service.FlowTemplateJsonService;
import scip.engine.service.FlowTemplateService;
import scip.entity.FlowFormEntity;
import scip.exception.WorkFlowException;
import scip.permission.entity.UserEntity;
import scip.util.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;


/**
 * 流程引擎
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Service
public class FlowTemplateServiceImpl extends ServiceImpl<FlowTemplateMapper, FlowTemplateEntity> implements FlowTemplateService {

    @Autowired
    private FlowTaskService flowTaskService;
    @Autowired
    private UserProvider userProvider;
    @Autowired
    private ServiceAllUtil serviceUtil;
    @Autowired
    private FlowEngineVisibleService flowEngineVisibleService;
    @Autowired
    private FlowTemplateJsonService flowTemplateJsonService;

    @Override
    public List<FlowTemplateEntity> getPageList(FlowPagination pagination) {
        // 定义变量判断是否需要使用修改时间倒序
        boolean flag = false;
        UserInfo userInfo = userProvider.get();
        QueryWrapper<FlowTemplateEntity> queryWrapper = new QueryWrapper<>();
        if (!userInfo.getIsAdministrator()) {
            List<FlowEngineVisibleEntity> visibleFlowList = flowEngineVisibleService.getVisibleFlowList(userInfo.getUserId(), "2" );
            List<String> tempId = visibleFlowList.stream().map(FlowEngineVisibleEntity::getFlowId).collect(Collectors.toList());
            tempId.addAll(flowTemplateJsonService.getMonitorList().stream().map(FlowTemplateJsonEntity::getTemplateId).collect(Collectors.toList()));
            if (tempId.size() == 0) {
                return new ArrayList<>();
            }
            queryWrapper.lambda().in(FlowTemplateEntity::getId, tempId);
        }
        if (StringUtil.isNotEmpty(pagination.getKeyword())) {
            flag = true;
            queryWrapper.lambda().like(FlowTemplateEntity::getFullName, pagination.getKeyword());
        }
        if (StringUtil.isNotEmpty(pagination.getCategory())) {
            flag = true;
            queryWrapper.lambda().eq(FlowTemplateEntity::getCategory, pagination.getCategory());
        }
        //排序
        queryWrapper.lambda().orderByAsc(FlowTemplateEntity::getSortCode).orderByDesc(FlowTemplateEntity::getCreatorTime);
        if (flag) {
            queryWrapper.lambda().orderByDesc(FlowTemplateEntity::getLastModifyTime);
        }
        Page<FlowTemplateEntity> page = new Page<>(pagination.getCurrentPage(), pagination.getPageSize());
        IPage<FlowTemplateEntity> userPage = this.page(page, queryWrapper);
        return pagination.setData(userPage.getRecords(), page.getTotal());
    }

    @Override
    public List<FlowTemplateEntity> getList(PaginationFlowEngine pagination) {
        // 定义变量判断是否需要使用修改时间倒序
        boolean flag = false;
        QueryWrapper<FlowTemplateEntity> queryWrapper = new QueryWrapper<>();
        if (ObjectUtil.isNotEmpty(pagination.getType())) {
            flag = true;
            queryWrapper.lambda().eq(FlowTemplateEntity::getType, pagination.getType());
        }
        if (StringUtil.isNotEmpty(pagination.getKeyword())) {
            flag = true;
            queryWrapper.lambda().like(FlowTemplateEntity::getFullName, pagination.getKeyword());
        }
        if (ObjectUtil.isNotEmpty(pagination.getEnabledMark())) {
            flag = true;
            queryWrapper.lambda().eq(FlowTemplateEntity::getEnabledMark, pagination.getEnabledMark());
        }
        //排序
        queryWrapper.lambda().orderByAsc(FlowTemplateEntity::getSortCode).orderByDesc(FlowTemplateEntity::getCreatorTime);
        if (flag) {
            queryWrapper.lambda().orderByDesc(FlowTemplateEntity::getLastModifyTime);
        }
        queryWrapper.lambda().select(
                FlowTemplateEntity::getId, FlowTemplateEntity::getEnCode,
                FlowTemplateEntity::getFullName,
                FlowTemplateEntity::getType, FlowTemplateEntity::getIcon,
                FlowTemplateEntity::getCategory, FlowTemplateEntity::getIconBackground,
                FlowTemplateEntity::getSortCode, FlowTemplateEntity::getEnabledMark,
                FlowTemplateEntity::getCreatorTime, FlowTemplateEntity::getCreatorUserId
        );
        return this.list(queryWrapper);
    }

    @Override
    public FlowTemplateEntity getInfo(String id) throws WorkFlowException {
        QueryWrapper<FlowTemplateEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(FlowTemplateEntity::getId, id);
        FlowTemplateEntity FlowTemplateEntity = this.getOne(queryWrapper);
        if (FlowTemplateEntity == null) {
            throw new WorkFlowException(MsgCode.WF113.get());
        }
        return FlowTemplateEntity;
    }

    @Override
    public boolean isExistByFullName(String fullName, String id) {
        QueryWrapper<FlowTemplateEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(FlowTemplateEntity::getFullName, fullName);
        queryWrapper.lambda().eq(FlowTemplateEntity::getType, 0);
        if (!StringUtils.isEmpty(id)) {
            queryWrapper.lambda().ne(FlowTemplateEntity::getId, id);
        }
        return this.count(queryWrapper) > 0 ? true : false;
    }

    @Override
    public boolean isExistByEnCode(String enCode, String id) {
        QueryWrapper<FlowTemplateEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(FlowTemplateEntity::getEnCode, enCode);
        if (!StringUtils.isEmpty(id)) {
            queryWrapper.lambda().ne(FlowTemplateEntity::getId, id);
        }
        return this.count(queryWrapper) > 0 ? true : false;
    }

    @Override
    @DSTransactional
    public void create(FlowTemplateEntity entity, FlowTemplateJsonEntity templatejson) throws WorkFlowException {
        String temJsonId = RandomUtil.uuId();
        if (entity.getId() == null) {
            entity.setId(RandomUtil.uuId());
        }
        boolean formType = entity.getType() == 1;
        entity.setCreatorUserId(userProvider.get().getUserId());
        entity.setCreatorTime(new Date());
        this.saveOrUpdate(entity);
        List<FlowEngineVisibleEntity> visibleList = visibleList(templatejson, formType, temJsonId);
        List<String> tempIdList = new ArrayList() {{
            add(entity.getId());
        }};
        int version = flowTemplateJsonService.getTemplateList(tempIdList).stream().map(FlowTemplateJsonEntity::getVersion).mapToInt(Integer::parseInt).max().orElse(0) + 1;
        templatejson.setVersion(version + "" );
        templatejson.setEnabledMark(version == 1 ? 1 : 0);
        templatejson.setVisibleType(visibleList.size() == 0 ? 0 : 1);
        templatejson.setId(temJsonId);
        templatejson.setTemplateId(entity.getId());
        flowTemplateJsonService.create(templatejson);
        for (int i = 0; i < visibleList.size(); i++) {
            FlowEngineVisibleEntity visibleEntity = visibleList.get(i);
            visibleEntity.setId(RandomUtil.uuId());
            visibleEntity.setFlowId(templatejson.getId());
            visibleEntity.setSortCode(Long.parseLong(i + "" ));
            flowEngineVisibleService.save(visibleEntity);
        }
    }


    @Override
    @DSTransactional
    public FlowTemplatVO updateVisible(String id, FlowTemplateEntity entity, FlowTemplateJsonEntity templatejson) throws WorkFlowException {
        UserInfo userInfo = userProvider.get();
        //判断流程任务是否被使用
        List<FlowTaskEntity> flowList = flowTaskService.getFlowList(templatejson.getId());
        boolean formType = entity.getType() == 1;
        FlowTemplateJsonEntity info = flowTemplateJsonService.getInfo(templatejson.getId());
        boolean ischange = StringUtil.isNotEmpty(info.getFlowTemplateJson()) && !info.getFlowTemplateJson().equals(templatejson.getFlowTemplateJson());//json变化才新增版本，true=变化
        String temJsonId = flowList.size() > 0 && ischange ? RandomUtil.uuId() : templatejson.getId();
        FlowTemplatVO vo = new FlowTemplatVO();
        vo.setId(temJsonId);
        if (flowList.size() > 0) {
            List<FlowEngineVisibleEntity> visibleList = visibleList(templatejson, formType, temJsonId);
            entity.setId(id);
            entity.setLastModifyTime(new Date());
            entity.setLastModifyUserId(userInfo.getUserId());
            this.updateById(entity);
            vo.setIsMainVersion(!info.getFlowTemplateJson().equals(templatejson.getFlowTemplateJson()));
            if (ischange) {
                List<String> templateIdList = new ArrayList() {{
                    add(entity.getId());
                }};
                int version = flowTemplateJsonService.getTemplateList(templateIdList).stream().map(FlowTemplateJsonEntity::getVersion).mapToInt(Integer::parseInt).max().orElse(0) + 1;
                templatejson.setVersion(version + "" );
                templatejson.setEnabledMark(0);
                templatejson.setVisibleType(visibleList.size() == 0 ? 0 : 1);
                templatejson.setId(temJsonId);
                templatejson.setTemplateId(entity.getId());
                flowTemplateJsonService.create(templatejson);
                for (int i = 0; i < visibleList.size(); i++) {
                    FlowEngineVisibleEntity visibleEntity = visibleList.get(i);
                    visibleEntity.setId(RandomUtil.uuId());
                    visibleEntity.setFlowId(templatejson.getId());
                    visibleEntity.setSortCode(Long.parseLong(i + "" ));
                    flowEngineVisibleService.save(visibleEntity);
                }
            }
        } else {
            List<FlowEngineVisibleEntity> visibleList = visibleList(templatejson, formType, temJsonId);
            entity.setId(id);
            entity.setLastModifyTime(new Date());
            entity.setLastModifyUserId(userProvider.get().getUserId());
            this.updateById(entity);
            flowEngineVisibleService.deleteVisible(templatejson.getId());
            templatejson.setVisibleType(visibleList.size() == 0 ? 0 : 1);
            flowTemplateJsonService.update(templatejson.getId(), templatejson);
            for (int i = 0; i < visibleList.size(); i++) {
                FlowEngineVisibleEntity visibleEntity = visibleList.get(i);
                visibleEntity.setId(RandomUtil.uuId());
                visibleEntity.setFlowId(templatejson.getId());
                visibleEntity.setSortCode(Long.parseLong(i + "" ));
                flowEngineVisibleService.save(visibleEntity);
            }
        }
        return vo;
    }

    @Override
    public boolean update(String id, FlowTemplateEntity entity) throws WorkFlowException {
        entity.setId(id);
        FlowTemplateJsonEntity templateJson = flowTemplateJsonService.getIsMain(id);
        if (StringUtil.isEmpty(templateJson.getFlowTemplateJson())) {
            throw new WorkFlowException("主版本没有内容" );
        }
        boolean flag = this.updateById(entity);
        return flag;
    }

    @Override
    @DSTransactional
    public void copy(FlowTemplateEntity entity, FlowTemplateJsonEntity templateJsonEntity) throws WorkFlowException {
        try {
            this.create(entity, templateJsonEntity);
        } catch (Exception e) {
            log.error(e.getMessage());
            throw new WorkFlowException(MsgCode.WF103.get());
        }
    }

    @Override
    @DSTransactional
    public void delete(FlowTemplateEntity entity) throws WorkFlowException {
        List<FlowTaskEntity> flowTaskList = flowTaskService.getTemplateIdList(entity.getId());
        if (flowTaskList.size() > 0) {
            throw new WorkFlowException("该流程内工单任务流转未结束，无法删除！" );
        }
        List<String> templateIdList = new ArrayList() {{
            add(entity.getId());
        }};
        List<FlowTemplateJsonEntity> list = flowTemplateJsonService.getTemplateList(templateIdList);
        this.removeById(entity.getId());
        for (FlowTemplateJsonEntity templateJson : list) {
            List<String> sendConfigIdList = flowTemplateJsonService.sendMsgConfigList(templateJson);
            if (sendConfigIdList != null && sendConfigIdList.size() > 0) {
                serviceUtil.updateSendConfigUsed(entity.getId(), sendConfigIdList);
            }
            serviceUtil.deleteFormId(templateJson.getId());
            flowEngineVisibleService.deleteVisible(templateJson.getId());
            flowTemplateJsonService.deleteFormFlowId(templateJson);
        }
    }

    @Override
    public FlowExportModel exportData(String id) throws WorkFlowException {
        FlowTemplateEntity entity = getInfo(id);
        FlowTemplateJsonEntity templateJson = flowTemplateJsonService.getIsMain(id);
        List<String> flowIdList = new ArrayList() {{
            add(templateJson.getId());
            add(entity.getId());
        }};
        List<FlowEngineVisibleEntity> visibleList = flowEngineVisibleService.getList(flowIdList);
        FlowExportModel model = new FlowExportModel();
        model.setVisibleList(visibleList);
        model.setTemplateEntity(entity);
        model.setTemplateJsonEntity(templateJson);
        return model;
    }

    @Override
    @DSTransactional
    public void ImportData(FlowTemplateEntity entity, FlowTemplateJsonEntity templateJson, List<FlowEngineVisibleEntity> visibleList) throws WorkFlowException {
        if (entity != null) {
            if (isExistByFullName(entity.getFullName(), null)) {
                throw new WorkFlowException("流程名称不能重复" );
            }
            if (isExistByEnCode(entity.getEnCode(), null)) {
                throw new WorkFlowException("流程编码不能重复" );
            }
            try {
                this.save(entity);
                if (templateJson != null) {
                    flowTemplateJsonService.save(templateJson);
                }
                if (visibleList != null) {
                    for (int i = 0; i < visibleList.size(); i++) {
                        flowEngineVisibleService.save(visibleList.get(i));
                    }
                }
            } catch (Exception e) {
                throw new WorkFlowException(MsgCode.IMP003.get());
            }
        }
    }

    @Override
    public List<FlowTemplateListVO> getTreeList(PaginationFlowEngine pagination, boolean isList) {
        List<FlowTemplateEntity> data = isList ? getList(pagination) : getFlowFormList();
        List<DictionaryDataEntity> dictionList = serviceUtil.getDiList();
        Map<String, List<FlowTemplateEntity>> dataList = data.stream().collect(Collectors.groupingBy(FlowTemplateEntity::getCategory));
        List<FlowTemplateListVO> listVOS = new LinkedList<>();
        for (DictionaryDataEntity entity : dictionList) {
            FlowTemplateListVO model = new FlowTemplateListVO();
            model.setFullName(entity.getFullName());
            model.setId(entity.getId());
            List<FlowTemplateEntity> childList = dataList.get(entity.getId()) != null ? dataList.get(entity.getId()) : new ArrayList<>();
            model.setNum(childList.size());
            if (childList.size() > 0) {
                model.setChildren(JsonUtil.getJsonToList(childList, FlowTemplateListVO.class));
            }
            listVOS.add(model);
        }
        return listVOS;
    }

    @Override
    public List<FlowTemplateEntity> getFlowFormList() {
        FlowPagination flowPagination = new FlowPagination();
        flowPagination.setFlowType(0);
        List<FlowTemplateEntity> data = getListAll(flowPagination, false);
        return data;
    }

    @Override
    public List<FlowTemplateEntity> getFlowList(List<String> id) {
        List<FlowTemplateEntity> list = new ArrayList<>();
        if (id.size() > 0) {
            QueryWrapper<FlowTemplateEntity> queryWrapper = new QueryWrapper<>();
            queryWrapper.lambda().in(FlowTemplateEntity::getId, id);
            list = this.list(queryWrapper);
        }
        return list;
    }

    @Override
    public FlowTemplateEntity getFlowIdByCode(String code) throws WorkFlowException {
        QueryWrapper<FlowTemplateEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(FlowTemplateEntity::getEnCode, code);
        FlowTemplateEntity FlowTemplateEntity = this.getOne(queryWrapper);
        if (FlowTemplateEntity == null) {
            throw new WorkFlowException(MsgCode.WF113.get());
        }
        return FlowTemplateEntity;
    }

    @Override
    public List<FlowTemplateEntity> getListAll(FlowPagination pagination, boolean isPage) {
        // 定义变量判断是否需要使用修改时间倒序
        boolean flag = false;
        UserInfo userInfo = userProvider.get();
        boolean visibleType = userInfo.getIsAdministrator();
        QueryWrapper<FlowTemplateEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(FlowTemplateEntity::getEnabledMark, 1);
        if (!isPage || !visibleType) {
            List<String> id = flowEngineVisibleService.getVisibleFlowList(userInfo.getUserId()).stream().map(FlowEngineVisibleEntity::getFlowId).collect(Collectors.toList());
            List<String> listAll = flowTemplateJsonService.getListAll(id).stream().map(FlowTemplateJsonEntity::getTemplateId).collect(Collectors.toList());
            if (listAll.size() == 0) {
                return new ArrayList<>();
            }
            queryWrapper.lambda().in(FlowTemplateEntity::getId, listAll);
        }
        if (ObjectUtil.isNotEmpty(pagination.getFlowType())) {
            flag = true;
            queryWrapper.lambda().eq(FlowTemplateEntity::getType, pagination.getFlowType());
        }
        if (StringUtil.isNotEmpty(pagination.getKeyword())) {
            flag = true;
            queryWrapper.lambda().like(FlowTemplateEntity::getFullName, pagination.getKeyword());
        }
        if (StringUtil.isNotEmpty(pagination.getCategory())) {
            flag = true;
            queryWrapper.lambda().eq(FlowTemplateEntity::getCategory, pagination.getCategory());
        }
        queryWrapper.lambda().orderByAsc(FlowTemplateEntity::getSortCode).orderByDesc(FlowTemplateEntity::getCreatorTime);
        if (flag) {
            queryWrapper.lambda().orderByDesc(FlowTemplateEntity::getLastModifyTime);
        }
        queryWrapper.lambda().select(
                FlowTemplateEntity::getId, FlowTemplateEntity::getEnCode,
                FlowTemplateEntity::getFullName,
                FlowTemplateEntity::getType, FlowTemplateEntity::getIcon,
                FlowTemplateEntity::getCategory, FlowTemplateEntity::getIconBackground,
                FlowTemplateEntity::getCreatorUserId, FlowTemplateEntity::getSortCode,
                FlowTemplateEntity::getEnabledMark, FlowTemplateEntity::getCreatorTime
        );
        if (isPage) {
            Page<FlowTemplateEntity> page = new Page<>(pagination.getCurrentPage(), pagination.getPageSize());
            IPage<FlowTemplateEntity> userPage = this.page(page, queryWrapper);
            return pagination.setData(userPage.getRecords(), page.getTotal());
        } else {
            return this.list(queryWrapper);
        }
    }


    private List<FlowEngineVisibleEntity> visibleList(FlowTemplateJsonEntity entity, boolean formType, String temJsonId) throws WorkFlowException {
        List<FlowEngineVisibleEntity> visibleList = new ArrayList<>();
        String formData = StringUtil.isNotEmpty(entity.getFlowTemplateJson()) ? entity.getFlowTemplateJson() : "{}";
        ChildNode childNode = JsonUtil.getJsonToBean(formData, ChildNode.class);
        Properties properties = childNode.getProperties();
        if (formType) {
            FlowFormEntity form = serviceUtil.getForm(properties.getFormId());
            if (entity.getId() == null) {//新增
                if (form != null) {
                    if (StringUtil.isNotEmpty(form.getFlowId())) {
                        throw new WorkFlowException(MsgCode.WF127.get());
                    }
                }
            } else {//修改
                FlowTemplateJsonEntity thisVersion = flowTemplateJsonService.getInfo(entity.getId());
                if (form != null && StringUtil.isNotEmpty(form.getFlowId())) {
                    FlowTemplateJsonEntity oldeVersion = flowTemplateJsonService.getInfo(form.getFlowId());//同流程不同版本情况也可以保存
                    if (StringUtil.isNotEmpty(form.getFlowId()) && !thisVersion.getTemplateId().equals(oldeVersion.getTemplateId())) {
                        throw new WorkFlowException(MsgCode.WF127.get());
                    }
                }
            }
            //清空 原先绑定的功能表单流程id
            List<FlowFormEntity> flowIdList = serviceUtil.getFlowIdList(temJsonId);
            for (FlowFormEntity formEntity : flowIdList) {
                formEntity.setFlowId(null);
                serviceUtil.updateForm(formEntity);
            }
            //更新 绑定新的功能表单流程id
            form.setFlowId(temJsonId);
            serviceUtil.updateForm(form);
        }
        //可见的用户
        for (String user : properties.getInitiator()) {
            FlowEngineVisibleEntity visible = new FlowEngineVisibleEntity();
            visible.setOperatorId(user);
            visible.setOperatorType("user" );
            visible.setType("1" );
            visibleList.add(visible);
        }
        //可见的岗位
        for (String position : properties.getInitiatePos()) {
            FlowEngineVisibleEntity visible = new FlowEngineVisibleEntity();
            visible.setOperatorId(position);
            visible.setOperatorType("position" );
            visible.setType("1" );
            visibleList.add(visible);
        }
        //可见的角色
        for (String role : properties.getInitiateRole()) {
            FlowEngineVisibleEntity visible = new FlowEngineVisibleEntity();
            visible.setOperatorId(role);
            visible.setOperatorType("role" );
            visible.setType("1" );
            visibleList.add(visible);
        }
        //20220601添加功能
        //可见的部门
        for (String department : properties.getInitiateOrg()) {
            FlowEngineVisibleEntity visible = new FlowEngineVisibleEntity();
            visible.setOperatorId(department);
            visible.setOperatorType("organize" );
            visible.setType("1" );
            visibleList.add(visible);
        }
        //可见的分组
        for (String group : properties.getInitiateGroup()) {
            FlowEngineVisibleEntity visible = new FlowEngineVisibleEntity();
            visible.setOperatorId(group);
            visible.setOperatorType("group" );
            visible.setType("1" );
            visibleList.add(visible);
        }
        List<ChildNodeList> nodeListAll = new ArrayList<>();
        List<ConditionList> conditionListAll = new ArrayList<>();
        FlowJsonUtil.getTemplateAll(childNode, nodeListAll, conditionListAll);
        List<String> formId = nodeListAll.stream().filter(t -> StringUtil.isNotEmpty(t.getProperties().getFormId())).map(t -> t.getProperties().getFormId()).collect(Collectors.toList());
        serviceUtil.formIdList(formId, temJsonId);
        return visibleList;
    }

    @Override
    public List<FlowTemplateEntity> getListByFlowIds(FlowDelegateStartPagination pagination, List<String> listAll, Boolean isAll, Boolean isPage, String userId) {
        // 定义变量判断是否需要使用修改时间倒序
        boolean flag = false;
        QueryWrapper<FlowTemplateEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(FlowTemplateEntity::getEnabledMark, 1);
        List<String> listIn = new ArrayList<>();
        List<String> listVisible = null;
        if (StringUtil.isNotEmpty(userId)) {//当用户不为空的时候【判断该用户的权限
            UserEntity userInfo = serviceUtil.getUserInfo(userId);
            boolean visibleType = "1".equals(userInfo.getIsAdministrator());
            if (!visibleType) {
                List<String> id = flowEngineVisibleService.getVisibleFlowList(userInfo.getId()).stream().map(FlowEngineVisibleEntity::getFlowId).collect(Collectors.toList());
                //可见列表
                listVisible = flowTemplateJsonService.getListAll(id).stream().map(FlowTemplateJsonEntity::getTemplateId).collect(Collectors.toList());
            }
            if (CollectionUtil.isNotEmpty(listVisible) && CollectionUtil.isNotEmpty(listAll)) {
                for (String str : listAll) {
                    if (listVisible.contains(str)) {
                        listIn.add(str);
                    }
                }
            } else if (isAll) {
                listIn = listVisible;
            }
        } else {//不判断用户权限
            listIn = listAll;
        }
        if (CollectionUtil.isEmpty(listIn) && !isAll) {
            return new ArrayList<>();
        }
        if (CollectionUtil.isNotEmpty(listIn)) {
            queryWrapper.lambda().in(FlowTemplateEntity::getId, listIn);
        }
        if (StringUtil.isNotEmpty(pagination.getKeyword())) {
            flag = true;
            queryWrapper.lambda().like(FlowTemplateEntity::getFullName, pagination.getKeyword());
        }
        if (StringUtil.isNotEmpty(pagination.getCategory())) {
            flag = true;
            queryWrapper.lambda().eq(FlowTemplateEntity::getCategory, pagination.getCategory());
        }
        if (StringUtil.isNotEmpty(pagination.getFlowType())) {
            flag = true;
            queryWrapper.lambda().eq(FlowTemplateEntity::getType, Integer.parseInt(pagination.getFlowType()));
        }
        queryWrapper.lambda().orderByAsc(FlowTemplateEntity::getSortCode).orderByDesc(FlowTemplateEntity::getCreatorTime);
        if (flag) {
            queryWrapper.lambda().orderByDesc(FlowTemplateEntity::getLastModifyTime);
        }
        queryWrapper.lambda().select(
                FlowTemplateEntity::getId, FlowTemplateEntity::getEnCode,
                FlowTemplateEntity::getFullName,
                FlowTemplateEntity::getType, FlowTemplateEntity::getIcon,
                FlowTemplateEntity::getCategory, FlowTemplateEntity::getIconBackground,
                FlowTemplateEntity::getCreatorUserId, FlowTemplateEntity::getSortCode,
                FlowTemplateEntity::getEnabledMark, FlowTemplateEntity::getCreatorTime
        );
        if (isPage) {
            Page<FlowTemplateEntity> page = new Page<>(pagination.getCurrentPage(), pagination.getPageSize());
            IPage<FlowTemplateEntity> userPage = this.page(page, queryWrapper);
            return pagination.setData(userPage.getRecords(), page.getTotal());
        } else {
            return list(queryWrapper);
        }

    }


}
