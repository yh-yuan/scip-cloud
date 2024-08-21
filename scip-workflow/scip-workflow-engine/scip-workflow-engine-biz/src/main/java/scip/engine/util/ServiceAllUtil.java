package scip.engine.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import scip.base.*;
import scip.database.model.dbtable.DbTableFieldModel;
import scip.database.model.entity.DbLinkEntity;
import scip.engine.entity.FlowFormDataEntity;
import scip.engine.service.ScipFlowFormDataService;
import scip.entity.FlowFormEntity;
import scip.exception.WorkFlowException;
import scip.form.FlowFormDataApi;
import scip.form.FlowFormApi;
import scip.message.SendMsgConfigApi;
import scip.model.flow.FlowFormDataModel;
import scip.permission.model.user.UserByRoleVO;
import scip.permission.model.user.UserModel;
import scip.permission.*;
import scip.message.model.SentMessageForm;
import scip.message.SentMessageApi;
import scip.base.entity.DictionaryDataEntity;
import scip.permission.entity.*;
import scip.util.StringUtil;
import scip.util.enums.DictionaryDataEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author ：scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Component
public class ServiceAllUtil {

    @Autowired
    private ScipFlowFormDataService flowFormDataService;

    @Autowired
    private DataSourceApi dblinkService;
    @Autowired
    private DataModelApi dbTableService;
    @Autowired
    private DictionaryDataApi dictionaryDataService;
    @Autowired
    private UserRelationApi userRelationService;
    @Autowired
    private UserApi userService;
    @Autowired
    private RoleApi roleService;
    @Autowired
    private OrganizeApi organizeService;
    @Autowired
    private PositionApi positionService;
    @Autowired
    private BillRuleApi billRuleService;
    @Autowired
    private DataInterFaceApi dataInterfaceService;
    @Autowired
    private SentMessageApi sentMessageUtil;
    @Autowired
    private FlowFormDataApi flowDataService;
    @Autowired
    private FlowFormApi flowFormService;
    @Autowired
    private SendMsgConfigApi sendMessageConfigService;

    //--------------------------------数据连接------------------------------
    public DbLinkEntity getDbLink(String dbLink) {
        DbLinkEntity link = StringUtil.isNotEmpty(dbLink) ? dblinkService.getInfo(dbLink) : null;
        return link;
    }

    public void createTable(List<DbTableFieldModel> dbTable) throws Exception {
        dbTableService.createTable(dbTable);
    }

    public void addField(DbTableFieldModel dbTable) throws Exception {
        dbTableService.addField(dbTable);
    }

    //--------------------------------数据字典------------------------------
    public List<DictionaryDataEntity> getDiList() {
        List<DictionaryDataEntity> dictionList = dictionaryDataService.getListByTypeDataCode(DictionaryDataEnum.FLOWWOEK_ENGINE.getDictionaryTypeId()).getData();
        return dictionList;
    }

    public List<DictionaryDataEntity> getDictionName(List<String> id) {
        List<DictionaryDataEntity> dictionList = dictionaryDataService.getDictionName(id);
        return dictionList;
    }

    //--------------------------------用户关系表------------------------------
    public List<UserRelationEntity> getListByUserIdAll(List<String> id) {
        List<UserRelationEntity> list = userRelationService.getListByUserIdAll(id);
        return list;
    }

    public List<UserRelationEntity> getListByObjectIdAll(List<String> id) {
        List<UserRelationEntity> list = userRelationService.getListByObjectIdAll(id);
        return list;
    }

    public String getAdmin() {
        UserEntity admin = userService.getInfoByAccount("admin");
        return admin.getId();
    }

    //--------------------------------用户------------------------------
    public List<UserEntity> getUserName(List<String> id) {
        List<UserEntity> list = getUserName(id, false);
        return list;
    }

    public List<UserEntity> getListByManagerId(String managerId) {
        List<UserEntity> list = StringUtil.isNotEmpty(managerId) ? userService.getListByManagerId(managerId) : new ArrayList<>();
        return list;
    }

    public List<UserEntity> getUserName(List<String> id, boolean enableMark) {
        List<UserEntity> list = userService.getUserName(id);
        if (enableMark) {
            list = list.stream().filter(t -> t.getEnabledMark() != 0).collect(Collectors.toList());
        }
        return list;
    }

    public List<UserEntity> getUserName(List<String> id, Pagination pagination) {
        UserModel userModel = new UserModel();
        userModel.setId(id);
        userModel.setPagination(pagination);
        List<UserEntity> list = userService.getUserNamePagination(userModel);
        return list;
    }

    public UserEntity getUserInfo(String id) {
        UserEntity entity = null;
        if (StringUtil.isNotEmpty(id)) {
            entity = id.equalsIgnoreCase("admin") ? userService.getInfoByAccount(id) : userService.getInfoById(id);
        }
        return entity;
    }

    public UserEntity getByRealName(String realName) {
        UserEntity entity = StringUtil.isNotEmpty(realName) ? userService.getByRealName(realName) : null;
        return entity;
    }

    public List<UserByRoleVO> getListByAuthorize(String organizeId) {
        List<UserByRoleVO> list = userService.getUserByRoleList(organizeId);
        return list;
    }

    //--------------------------------单据规则------------------------------
    public String getBillNumber(String enCode) {
        String billNo = "";
        try {
            billNo = billRuleService.getBillNumber(enCode).getData();
        } catch (Exception e) {

        }
        return billNo;
    }

    public void useBillNumber(String enCode) {
        billRuleService.useBillNumber(enCode);
    }

    //--------------------------------角色------------------------------
    public List<RoleEntity> getListByIds(List<String> id) {
        List<RoleEntity> list = roleService.getListByIds(id);
        return list;
    }

    //--------------------------------组织------------------------------
    public List<OrganizeEntity> getOrganizeName(List<String> id) {
        List<OrganizeEntity> list = organizeService.getOrganizeName(id);
        return list;
    }

    public OrganizeEntity getOrganizeInfo(String id) {
        OrganizeEntity entity = StringUtil.isNotEmpty(id) ? organizeService.getInfoById(id) : null;
        return entity;
    }

    public OrganizeEntity getOrganizeFullName(String fullName) {
        OrganizeEntity entity = organizeService.getByFullName(fullName);
        return entity;
    }

    public List<OrganizeEntity> getOrganizeId(String organizeId) {
        List<OrganizeEntity> organizeList = organizeService.getOrganizeId(organizeId);
        Collections.reverse(organizeList);
        return organizeList;
    }

    public List<OrganizeEntity> getDepartmentAll(String organizeId) {
        List<OrganizeEntity> departmentAll = organizeService.getOrganizeDepartmentAll(organizeId);
        return departmentAll;
    }

    //--------------------------------岗位------------------------------
    public List<PositionEntity> getPositionName(List<String> id) {
        List<PositionEntity> list = positionService.getPositionName(id);
        return list;
    }

    public PositionEntity getPositionFullName(String fullName) {
        PositionEntity entity = positionService.getByFullName(fullName);
        return entity;
    }

    public PositionEntity getPositionInfo(String id) {
        PositionEntity entity = StringUtil.isNotEmpty(id) ? positionService.queryInfoById(id) : null;
        return entity;
    }

    //--------------------------------远端------------------------------
    public void infoToId(String interId, Map<String, String> parameterMap) {
        dataInterfaceService.getDataInterfaceInfo(interId, parameterMap);
    }

    //--------------------------------发送消息------------------------------
    public void sendMessage(List<SentMessageForm> messageListAll) {
        messageListAll.parallelStream().forEach( x-> {
            if (x.getToUserIds().size() > 0) {
                if (x.isSysMessage()) {
                    sentMessageUtil.sendMessage(x);
                }
            }
        });
//        for (SentMessageForm messageForm : messageListAll) {
//            if (messageForm.getToUserIds().size() > 0) {
//                if (messageForm.isSysMessage()) {
//                    sentMessageUtil.sendMessage(messageForm);
//                }
//            }
//        }
    }

    //------------------------------表单数据-------------------------------
    public void createOrUpdate(String formId, String id, Map<String, Object> map) throws WorkFlowException {
        this.createOrUpdateDelegateUser(formId, id, map, null);
    }

    public void createOrUpdateDelegateUser(String formId, String id, Map<String, Object> map, UserEntity delegetUser) throws WorkFlowException {
        FlowFormDataModel model = FlowFormDataModel.builder().formId(formId).id(id).map(map).delegateUser(delegetUser).build();
        ActionResult result = flowDataService.saveOrUpdate(model);
        if (result.getCode() != 200) {
            throw new WorkFlowException(result.getMessage());
        }
    }

    public Map<String, Object> infoData(String formId, String id) {
        FlowFormDataModel model = FlowFormDataModel.builder().formId(formId).id(id).build();
        Map<String, Object> dataAll = new HashMap<>();
        if (StringUtil.isNotEmpty(formId) && StringUtil.isNotEmpty(id)) {
            Map<String, Object> info = flowDataService.info(model);
            /**
             * 2023-05-22 scip 表单信息获取
             */
            if (info.size() == 0) {
                FlowFormDataEntity flowFormData = flowFormDataService.getOne(id, formId);
                if(flowFormData != null) {
                    String formData = flowFormData.getFormData();
                    Map<String, Object> jsonMap = JSON.parseObject(formData, new TypeReference<HashMap<String, Object>>() {
                    });
                    info.putAll(jsonMap);
                }
            }
            Map<String, Object> data = new HashMap(16) {{
                putAll(info);
            }};
            for (String key : info.keySet()) {
                if (info.get(key) instanceof Map) {
                    Map<String, Object> mastTableMap = (Map<String, Object>) info.get(key);
                    for (String mastKey : mastTableMap.keySet()) {
                        data.put("scip_" + key + "_scip_" + mastKey, mastTableMap.get(mastKey));
                    }
                }
            }
            dataAll.putAll(data);
        }
        return dataAll;
    }

    //------------------------------表单对象-------------------------------
    public FlowFormEntity getForm(String id) {
        FlowFormEntity form = StringUtil.isNotEmpty(id) ? flowFormService.getById(id) : null;
        return form;
    }

    public List<FlowFormEntity> getFlowIdList(String id) {
        List<FlowFormEntity> list = StringUtil.isNotEmpty(id) ? flowFormService.getFlowIdList(id) : new ArrayList<>();
        return list;
    }

    public void updateForm(FlowFormEntity entity) {
        flowFormService.updateForm(entity);
    }

    public void formIdList(List<String> formId, String tempJsonId) {
        flowFormService.saveFlowIdByFormIds(tempJsonId, formId);
    }

    public void deleteFormId(String tempJsonId) {
        flowFormService.saveFlowIdByFormIds(tempJsonId, new ArrayList<>());
    }

    public void updateSendConfigUsed(String id, List<String> idList) {
        sendMessageConfigService.updateUsed(id, idList);
    }

}
