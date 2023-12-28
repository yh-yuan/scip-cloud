package scip.engine.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import scip.engine.entity.FlowDelegateEntity;
import scip.engine.entity.FlowEngineVisibleEntity;
import scip.engine.entity.FlowTemplateEntity;
import scip.engine.entity.FlowTemplateJsonEntity;
import scip.engine.model.flowcandidate.FlowCandidateUserModel;
import scip.engine.model.flowdelegate.FlowDelegateCrForm;
import scip.engine.model.flowdelegate.FlowDelegatePagination;
import scip.engine.model.flowdelegate.FlowDelegateStartPagination;
import scip.engine.model.flowtemplate.FlowPageListVO;
import scip.base.vo.ListVO;
import scip.engine.mapper.FlowDelegateMapper;
import scip.engine.service.FlowDelegateService;
import scip.engine.service.FlowEngineVisibleService;
import scip.engine.service.FlowTemplateJsonService;
import scip.engine.service.FlowTemplateService;
import scip.engine.util.ServiceAllUtil;
import scip.exception.WorkFlowException;
import scip.permission.constant.PermissionConst;
import scip.permission.entity.OrganizeEntity;
import scip.permission.entity.UserEntity;
import scip.permission.entity.UserRelationEntity;
import scip.util.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 流程委托
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Service
public class FlowDelegateServiceImpl extends ServiceImpl<FlowDelegateMapper, FlowDelegateEntity> implements FlowDelegateService {

    @Autowired
    private ServiceAllUtil serviceUtil;
    @Autowired
    private UserProvider userProvider;
    @Autowired
    private FlowTemplateService flowTemplateService;
    @Autowired
    private FlowTemplateJsonService flowTemplateJsonService;
    @Autowired
    private FlowEngineVisibleService flowEngineVisibleService;

    @Override
    public List<FlowDelegateEntity> getList(FlowDelegatePagination pagination) {
        // 定义变量判断是否需要使用修改时间倒序
        boolean flag = false;
        String userId = userProvider.get().getUserId();
        QueryWrapper<FlowDelegateEntity> queryWrapper = new QueryWrapper<>();
        if ("2".equals(pagination.getMyOrDelagateToMe())) {//MyOrDelagateToMe=2查询委托给我的列表
            queryWrapper.lambda().eq(FlowDelegateEntity::getToUserId, userId);
        } else {
//            if (!userProvider.get().getIsAdministrator()) {//非超管
//                List<UserByRoleVO> list = serviceUtil.getListByAuthorize("0");
//                if (CollectionUtils.isNotEmpty(list)) {//是分管
//                    List<String> userIds = new ArrayList<>();
//                    for (UserByRoleVO item : list) {
//                        List<UserByRoleVO> listByAuthorize = serviceUtil.getListByAuthorize(item.getId());
//                        userIds.addAll(listByAuthorize.stream().map(UserByRoleVO::getId).collect(Collectors.toList()));
//                    }
//                    queryWrapper.lambda().and(
//                                    t -> t.eq(FlowDelegateEntity::getUserId, userId))
//                            .or().in(FlowDelegateEntity::getUserId, userIds);
//                } else {
//                    queryWrapper.lambda().eq(FlowDelegateEntity::getUserId, userId);
//                }
//            }
            queryWrapper.lambda().eq(FlowDelegateEntity::getUserId, userId);
        }

        if (!StringUtils.isEmpty(pagination.getKeyword())) {
            flag = true;
            queryWrapper.lambda().and(
                    t -> t.like(FlowDelegateEntity::getFlowName, pagination.getKeyword())
                            .or().like(FlowDelegateEntity::getToUserName, pagination.getKeyword())
                            .or().like(FlowDelegateEntity::getUserName, pagination.getKeyword())
            );
        }
        //排序
        queryWrapper.lambda().orderByAsc(FlowDelegateEntity::getFSortCode).orderByDesc(FlowDelegateEntity::getCreatorTime);
        if (flag) {
            queryWrapper.lambda().orderByDesc(FlowDelegateEntity::getLastModifyTime);
        }
        Page page = new Page(pagination.getCurrentPage(), pagination.getPageSize());
        IPage<FlowDelegateEntity> flowDelegateEntityPage = this.page(page, queryWrapper);
        return pagination.setData(flowDelegateEntityPage.getRecords(), page.getTotal());
    }


    @Override
    public List<FlowDelegateEntity> getList() {
        String userId = userProvider.get().getUserId();
        QueryWrapper<FlowDelegateEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().and(
                t -> t.eq(FlowDelegateEntity::getCreatorUserId, userId)
                        .or().eq(FlowDelegateEntity::getUserId, userId));
        return this.baseMapper.selectList(queryWrapper);
    }

    @Override
    public FlowDelegateEntity getInfo(String id) {
        QueryWrapper<FlowDelegateEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(FlowDelegateEntity::getId, id);
        return this.getOne(queryWrapper);
    }

    @Override
    public void delete(FlowDelegateEntity entity) {
        this.removeById(entity.getId());
    }

    @Override
    public void create(FlowDelegateEntity entity) {
        entity.setId(RandomUtil.uuId());
        entity.setFSortCode(RandomUtil.parses());
        entity.setCreatorUserId(userProvider.get().getUserId());
        this.save(entity);
    }

    @Override
    public List<FlowDelegateEntity> getUser(String touserId) {
        return getUser(null, null, touserId);
    }

    @Override
    public List<FlowDelegateEntity> getUser(String userId, String flowId, String touserId) {
        Date thisTime = DateUtil.getNowDate();
        QueryWrapper<FlowDelegateEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(FlowDelegateEntity::getType, "1");
        queryWrapper.lambda().le(FlowDelegateEntity::getStartTime, thisTime).ge(FlowDelegateEntity::getEndTime, thisTime);
        if (StringUtil.isNotEmpty(userId)) {
            queryWrapper.lambda().eq(FlowDelegateEntity::getUserId, userId);
        }
        if (StringUtil.isNotEmpty(touserId)) {
            queryWrapper.lambda().eq(FlowDelegateEntity::getToUserId, touserId);
        }
        List<FlowDelegateEntity> list = this.list(queryWrapper);
        List<FlowDelegateEntity> listRes = new ArrayList<>();
        if (StringUtil.isNotEmpty(flowId)) {
            for (FlowDelegateEntity item : list) {
                if (StringUtil.isNotEmpty(item.getFlowId())) {
                    String[] split = item.getFlowId().split(",");
                    if (Arrays.asList(split).contains(flowId)) {
                        listRes.add(item);
                    }
                } else {//为空是全部流程
                    listRes.add(item);
                }
            }
        } else {
            listRes = list;
        }
        return listRes;
    }

    @Override
    public boolean update(String id, FlowDelegateEntity entity) {
        entity.setId(id);
        entity.setLastModifyTime(new Date());
        entity.setLastModifyUserId(userProvider.get().getUserId());
        return this.updateById(entity);
    }

    @Override
    public List<FlowPageListVO> getflow(FlowDelegateStartPagination pagination) {
        List<FlowDelegateEntity> list = getLaunchDelagateList();
        List<String> listFlow = new ArrayList<>();
        List<FlowTemplateEntity> listReslut = null;
        if (CollectionUtils.isEmpty(list)) {
            return new ArrayList<>();
        }
        for (FlowDelegateEntity item : list) {
            if (StringUtil.isNotEmpty(item.getFlowId())) {
                listFlow.addAll(
                        flowTemplateService.getListByFlowIds(pagination, Arrays.asList(item.getFlowId().split(",")), false, false, item.getUserId())
                                .stream().map(FlowTemplateEntity::getId).collect(Collectors.toList()));
            } else {
                listFlow.addAll(flowTemplateService.getListByFlowIds(pagination, null, true, false, item.getUserId())
                        .stream().map(FlowTemplateEntity::getId).collect(Collectors.toList()));
            }
        }
        listReslut = flowTemplateService.getListByFlowIds(pagination, listFlow, false, false, null);
        List<String> templateList = listReslut.stream().map(FlowTemplateEntity::getId).collect(Collectors.toList());
        List<FlowTemplateJsonEntity> templateJsonList = flowTemplateJsonService.getMainList(templateList);
        for (FlowTemplateEntity template : listReslut) {
            FlowTemplateJsonEntity templateJsonEntity = templateJsonList.stream().filter(t -> t.getTemplateId().equals(template.getId())).findFirst().orElse(null);
            template.setId(templateJsonEntity != null ? templateJsonEntity.getId() : template.getId());
        }
        List<FlowPageListVO> listVO = JsonUtil.getJsonToList(listReslut, FlowPageListVO.class);
        return listVO;
    }

    @Override
    public ListVO<FlowCandidateUserModel> getUserListByFlowId(String flowId) throws WorkFlowException {
        FlowTemplateJsonEntity info = flowTemplateJsonService.getInfo(flowId);
        String templateId = info.getTemplateId();
        List<FlowDelegateEntity> list = getLaunchDelagateList();
        Set<UserEntity> userName = new HashSet<>();
        for (FlowDelegateEntity item : list) {
            //用户可见列表
            UserEntity userInfo = serviceUtil.getUserInfo(item.getUserId());
            boolean visibleType = "1".equals(userInfo.getIsAdministrator());
            List<String> listVisible = null;
            if (!visibleType) {
                List<String> id = flowEngineVisibleService.getVisibleFlowList(userInfo.getId()).stream().map(FlowEngineVisibleEntity::getFlowId).collect(Collectors.toList());
                //可见列表
                listVisible = flowTemplateJsonService.getListAll(id).stream().map(FlowTemplateJsonEntity::getTemplateId).collect(Collectors.toList());
            }
            //判断委托人是否有发起权限
            if (StringUtil.isNotEmpty(item.getFlowId())) {
                List<String> strings = Arrays.asList(item.getFlowId().split(","));
                if (strings.contains(templateId) && listVisible.contains(templateId)) {
                    userName.add(userInfo);
                }
            } else {
                if (listVisible.contains(templateId)) {
                    userName.add(userInfo);
                }
            }
        }
        List<String> userIdAll = userName.stream().map(UserEntity::getId).collect(Collectors.toList());
        Map<String, List<UserRelationEntity>> userMap = serviceUtil.getListByUserIdAll(userIdAll).stream().filter(t -> PermissionConst.ORGANIZE.equals(t.getObjectType())).collect(Collectors.groupingBy(UserRelationEntity::getUserId));
        List<FlowCandidateUserModel> jsonToList = new ArrayList<>();
        for (UserEntity entity : userName) {
            List<UserRelationEntity> listByUserId = userMap.get(entity.getId()) != null ? userMap.get(entity.getId()) : new ArrayList<>();
            StringJoiner joiner = new StringJoiner(",");
            for (UserRelationEntity relation : listByUserId) {
                List<OrganizeEntity> organizeId = serviceUtil.getOrganizeId(relation.getObjectId());
                if (organizeId.size() > 0) {
                    String organizeName = organizeId.stream().map(OrganizeEntity::getFullName).collect(Collectors.joining("/"));
                    joiner.add(organizeName);
                }
            }
            FlowCandidateUserModel vo = JsonUtil.getJsonToBean(entity, FlowCandidateUserModel.class);
            vo.setFullName(entity.getRealName() + "/" + entity.getAccount());
            vo.setHeadIcon(UploaderUtil.uploaderImg(entity.getHeadIcon()));
            vo.setOrganize(joiner.toString());
            jsonToList.add(vo);
        }
        ListVO<FlowCandidateUserModel> vo = new ListVO<>();
        vo.setList(jsonToList);
        return vo;
    }


    /**
     * 获取当前用户所有发起委托列表
     *
     * @param
     * @return
     * @copyright 上海建科
     *
     */
    private List<FlowDelegateEntity> getLaunchDelagateList() {
        String userId = userProvider.get().getUserId();
        Date thisTime = DateUtil.getNowDate();
        QueryWrapper<FlowDelegateEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(FlowDelegateEntity::getToUserId, userId);
        queryWrapper.lambda().le(FlowDelegateEntity::getStartTime, thisTime).ge(FlowDelegateEntity::getEndTime, thisTime);
        queryWrapper.lambda().like(FlowDelegateEntity::getType, 0);
        List<FlowDelegateEntity> list = this.baseMapper.selectList(queryWrapper);//全部发起委托
        return list;
    }

    @Override
    public List<FlowDelegateEntity> selectSameParamAboutDelaget(FlowDelegateCrForm model) {
        QueryWrapper<FlowDelegateEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(FlowDelegateEntity::getUserId, model.getUserId());
        queryWrapper.lambda().eq(FlowDelegateEntity::getToUserId, model.getToUserId());
        queryWrapper.lambda().eq(FlowDelegateEntity::getType, model.getType());
        List<FlowDelegateEntity> list = this.list(queryWrapper);
        return list;
    }
}
