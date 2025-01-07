package scip.onlinedev.util.onlineDevUtil;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.BeanUtils;
import scip.base.*;
import scip.base.entity.DictionaryDataEntity;
import scip.base.entity.ProvinceEntity;
import scip.base.entity.VisualdevEntity;
import scip.base.model.VisualDevJsonModel;
import scip.base.service.VisualdevService;
import scip.database.model.entity.DbLinkEntity;
import scip.database.util.DynamicDataSourceUtil;
import scip.engine.FlowTaskApi;
import scip.engine.entity.FlowTaskCurrentNode;
import scip.engine.entity.FlowTaskEntity;
import scip.exception.WorkFlowException;
import scip.form.FlowFormDataApi;
import scip.model.flow.DataModel;
import scip.model.visualJson.FieLdsModel;
import scip.model.visualJson.TableModel;
import scip.model.visualJson.TemplateJsonModel;
import scip.model.visualJson.UploaderTemplateModel;
import scip.model.visualJson.analysis.FormModel;
import scip.model.visualJson.config.ConfigModel;
import scip.model.visualJson.config.RegListModel;
import scip.onlinedev.mapper.VsiaulDevDataMapper;
import scip.onlinedev.model.OnlineDevData;
import scip.onlinedev.model.OnlineDevEnum.CacheKeyEnum;
import scip.onlinedev.model.OnlineDevEnum.MultipleControlEnum;
import scip.onlinedev.model.OnlineDevEnum.OnlineDataTypeEnum;
import scip.onlinedev.model.OnlineImport.ExcelImportModel;
import scip.onlinedev.model.OnlineImport.ImportFormCheckUniqueModel;
import scip.onlinedev.model.OnlineImport.OnlineCusCheckModel;
import scip.onlinedev.model.VisualdevModelDataInfoVO;
import scip.onlinedev.service.VisualDevInfoService;
import scip.onlinedev.service.VisualdevModelDataService;
import scip.onlinedev.util.OnlineDevDbUtil;
import scip.permission.*;
import scip.permission.constant.PermissionConst;
import scip.permission.entity.OrganizeEntity;
import scip.permission.entity.OrganizeRelationEntity;
import scip.permission.entity.UserEntity;
import scip.permission.entity.UserRelationEntity;
import scip.util.*;
import scip.util.data.DataSourceContextHolder;
import scip.util.visiual.ScipKeyConsts;
import lombok.Cleanup;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.dynamic.sql.SqlBuilder;
import org.mybatis.dynamic.sql.SqlTable;
import org.mybatis.dynamic.sql.render.RenderingStrategies;
import org.mybatis.dynamic.sql.select.render.SelectStatementProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 数据解析
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Slf4j
@Component
public class OnlineSwapDataUtils {
	@Autowired
	private RedisUtil redisUtil;
	@Autowired
	private DictionaryDataApi dictionaryDataApi;
	@Autowired
	private UserApi userApi;
	@Autowired
	private PositionApi positionApi;
	@Autowired
	private AreaApi areaApi;
	@Autowired
	private OrganizeApi organizeApi;
	@Autowired
	private VisualdevService visualdevService;
	@Autowired
	private VisualdevModelDataService visualdevModelDataService;
	@Autowired
	private DataInterFaceApi dataInterFaceApi;
	@Autowired
	private VisualDevInfoService visualDevInfoService;
	@Autowired
	private RoleApi roleApi;
	@Autowired
	private GroupApi groupApi;
	@Autowired
	private DataSourceApi dataSourceApi;
	@Autowired
	private OnlineDevInfoUtils onlineDevInfoUtils;
	@Autowired
	private FlowFormDataApi flowFormDataApi;
	@Autowired
	private BillRuleApi billRuleApi;
	@Autowired
	private OnlineDevDbUtil onlineDevDbUtil;
	@Autowired
	private VsiaulDevDataMapper vsiaulDevDataMapper;
	@Autowired
	private UserRelationApi userRelationApi;
	@Autowired
	private OrganizeRelationApi organizeRelationApi;
	@Autowired
	private FlowTaskApi flowTaskApi;

	public List<Map<String, Object>> getSwapList(List<Map<String, Object>> list, List<FieLdsModel> swapDataVoList, String visualDevId, Boolean inlineEdit,List<FormModel> codeList) {
		if (list.isEmpty()) {
			return list;
		}

		//预装数据后直接放入localCache 避免重新取Redis数据大量数据转换耗时
		Map<String, Object> localCache = new HashMap<>();
		Set<String> userList = new HashSet<>();
		Set<String> orgList = new HashSet<>();
		Set<String> posList = new HashSet<>();
		Set<String> allOrgList = new HashSet<>();
		Set<String> roleList = new HashSet<>();
		Set<String> groupList = new HashSet<>();
		localCache.put("__user_list", userList);
		localCache.put("__org_list", orgList);
		localCache.put("__pos_list", posList);
		localCache.put("__allOrg_list", allOrgList);
		localCache.put("__role_list", roleList);
		localCache.put("__group_list", groupList);

		//装填部分数据(用户,组织,岗位,角色)
//		pageIdList(list, swapDataVoList, localCache);

		sysNeedSwapData(swapDataVoList, visualDevId, localCache);

		//redis key
		String dsName = Optional.ofNullable(DataSourceContextHolder.getDatasourceId()).orElse("");
		//组织
		Map<Object, Object> orgMap = redisUtil.getMap(dsName + CacheKeyEnum.ORG.getName());
		orgMap = Optional.ofNullable(orgMap).orElse(new HashMap<>(20));
		//组织需要递归显示
		Map<Object, Object> allOrgMap = redisUtil.getMap(dsName + CacheKeyEnum.AllORG.getName());
		allOrgMap = Optional.ofNullable(allOrgMap).orElse(new HashMap<>(20));
		//岗位
		Map<Object, Object> posMap = redisUtil.getMap(dsName + CacheKeyEnum.POS.getName());
		posMap = Optional.ofNullable(posMap).orElse(new HashMap<>(20));
		//人员
		Map<Object, Object> userMap = redisUtil.getMap(dsName + CacheKeyEnum.USER.getName());
		userMap = Optional.ofNullable(userMap).orElse(new HashMap<>(20));
		//角色
		Map<Object, Object> roleMap = redisUtil.getMap(dsName + CacheKeyEnum.ROLE.getName());
		roleMap = Optional.ofNullable(roleMap).orElse(new HashMap<>(20));
		//分组
		Map<Object, Object> groupMap = redisUtil.getMap(dsName + CacheKeyEnum.GROUP.getName());
		groupMap = Optional.ofNullable(groupMap).orElse(new HashMap<>(20));
		//省市区
		Map<Object, Object> proMap = redisUtil.getMap(String.format("%s-%s-%d", dsName, "province", 1));
		List<Map<String, String>> proMapList = new ArrayList<>();
		if (proMap.size() == 0) {
			proMapList = fillProMap(dsName);
		} else {
			for (int i = 1; i <= 4; i++) {
				String redisKey = String.format("%s-%s-%d", dsName, "province", i);
				proMapList.add(redisUtil.getMap(redisKey));
			}
		}

		localCache.put("__user_map", userMap);
		localCache.put("__org_map", orgMap);
		localCache.put("__pos_map", posMap);
		localCache.put("__allOrg_map", allOrgMap);
		localCache.put("__role_map", roleMap);
		localCache.put("__group_map", groupMap);
		localCache.put("__pro_maplist", proMapList);

		writeRedisAndList(localCache, swapDataVoList, dsName, visualDevId, inlineEdit, list, codeList);
		return list;
	}



	private List<Map<String, Object>> writeRedisAndList(Map<String, Object> localCache, List<FieLdsModel> swapDataVoList, String dsName, String visualDevId, Boolean inlineEdit, List<Map<String, Object>> list, List<FormModel> codeList) {

		Map<String, Object> userMap = (Map<String, Object>) localCache.get("__user_map");
		Map<String, Object> orgMap = (Map<String, Object>) localCache.get("__org_map");
		Map<String, Object> posMap = (Map<String, Object>) localCache.get("__pos_map");
		Map<String, Object> allOrgMap = (Map<String, Object>) localCache.get("__allOrg_map");
		Map<String, Object> roleMap = (Map<String, Object>) localCache.get("__role_map");
		Map<String, Object> groupMap = (Map<String, Object>) localCache.get("__group_map");
		List<Map<String, String>> proMapList = (List<Map<String, String>>) localCache.get("__pro_maplist");

		List<Map<String, Object>> copyList=JSON.parseObject(JSON.toJSONString(list), List.class);

		for (FieLdsModel swapDataVo : swapDataVoList) {
			String scipKey = swapDataVo.getConfig().getScipKey();
			String swapVModel = swapDataVo.getVModel();
			String vModel = inlineEdit ? swapDataVo.getVModel() + "_name" : swapDataVo.getVModel();
			String dataType = swapDataVo.getConfig().getDataType();
			Boolean isMultiple = Objects.nonNull(swapDataVo.getMultiple()) ? swapDataVo.getMultiple() : false;
			int index=0;
			//获取数据当前节点名称
			Map<String, String> nodeNameMap = new HashMap<>();
			if(swapVModel.equals("F_CurrentTaskNodeName") && list.size() > 0) {
				List<String> ids = new ArrayList<>();
				list.forEach( x -> {
					Object id = x.getOrDefault("F_Id", null);
					if(id != null) {
						ids.add(String.valueOf(id));
					}
				});
				setCurrentNodeName(ids, nodeNameMap);
			}
			for (Map<String, Object> dataMap : list) {

				try {
					Map<String, Object> dataCopyMap = new HashMap<>(dataMap);
					Map<String, Map<String, Object>> dataDetailMap = new HashMap<>();
					if ((StringUtil.isEmpty(String.valueOf(dataMap.get(swapVModel)))
							|| String.valueOf(dataMap.get(swapVModel)).equals("[]")
							|| String.valueOf(dataMap.get(swapVModel)).equals("null"))
							&& !swapVModel.equals("F_CurrentTaskNodeName")) {
						if (scipKey.equals(ScipKeyConsts.CHILD_TABLE))  {
							dataMap.put(vModel, new ArrayList<>());
						} else {
//							dataCopyMap.putAll(dataMap);
							if (inlineEdit) {
								dataMap.put(swapVModel, null);
							}
							dataMap.put(vModel, null);
						}
						continue;
					} else if(swapVModel.equals("F_CurrentTaskNodeName")) {
						Object id = dataMap.getOrDefault("F_Id", null);
						if(id != null) {
							String currentNodeName = nodeNameMap.getOrDefault(id, "");
							dataMap.put(vModel, currentNodeName);
						}
					} else {
						//是否联动
						boolean DynamicNeedCache;
						String redisKey;
						switch (scipKey) {
							//公司组件
							case ScipKeyConsts.COMSELECT:
								//部门组件
							case ScipKeyConsts.DEPSELECT:
								//所属部门
							case ScipKeyConsts.CURRDEPT:
								//所属组织
							case ScipKeyConsts.CURRORGANIZE:
								if (orgMap.size() == 0) {
									orgMap = organizeApi.getOrgMap("id-fullName","");
									redisUtil.insert(dsName + CacheKeyEnum.ORG.getName(), orgMap, 60 * 5);
								}
								if ("all".equals(swapDataVo.getShowLevel())) {
									//多级组织
									List<OrganizeEntity> organizeList = organizeApi.getOrganizeId(String.valueOf(dataMap.get(swapVModel)));
									Collections.reverse(organizeList);
									String infoByOrgId = organizeList.stream().map(OrganizeEntity::getFullName).collect(Collectors.joining("/"));
									dataMap.put(vModel,infoByOrgId);
								} else {
									dataMap.put(vModel, OnlinePublicUtils.getDataInMethod(orgMap, dataMap.get(swapVModel), isMultiple));
								}
								break;

							//岗位组件
							case ScipKeyConsts.POSSELECT:
								//所属岗位
							case ScipKeyConsts.CURRPOSITION:
								if (posMap.size() == 0) {
									posMap = positionApi.getPosMap("id-fullName");
									redisUtil.insert(dsName + CacheKeyEnum.POS.getName(), posMap, 60 * 5);
								}
								String posData = OnlinePublicUtils.getDataInMethod(posMap, dataMap.get(swapVModel), isMultiple);
								if (ObjectUtil.isEmpty(dataMap.get(swapVModel))){
									dataMap.put(vModel, " ");
								} else {
									dataMap.put(vModel, posData);
								}
								break;

							//用户组件
							case ScipKeyConsts.USERSELECT:
								//创建用户
							case ScipKeyConsts.CREATEUSER:
								//修改用户
							case ScipKeyConsts.MODIFYUSER:
								if (userMap.size() == 0) {
									userMap = userApi.getUserMap("id-fullName");
									redisUtil.insert(dsName + visualDevId + CacheKeyEnum.USER.getName(), userMap, 60 * 5);
								}
								String userData = OnlinePublicUtils.getDataInMethod(userMap, dataMap.get(swapVModel), isMultiple);
								dataMap.put(vModel, userData);
								break;
							case ScipKeyConsts.CUSTOMUSERSELECT:
								List<String> dataNoSwapInMethod = OnlinePublicUtils.getDataNoSwapInMethod(dataMap.get(swapVModel));
								StringJoiner valueJoin = new StringJoiner(",");
								for (String data : dataNoSwapInMethod) {
									String id = data.contains("--") ? data.substring(0, data.lastIndexOf("--")) : data;
									String type = data.contains("--") ? data.substring(data.lastIndexOf("--") + 2) : "";
									Map<String, Object> cacheMap;
									switch (type) {
										case "role":
											if (roleMap.size() == 0) {
												roleMap = roleApi.getRoleMap("id-fullName");
												redisUtil.insert(dsName + CacheKeyEnum.ROLE.getName(), roleMap, 60 * 5);
											}
											cacheMap = roleMap;
											break;
										case "position":
											if (posMap.size() == 0) {
												posMap = positionApi.getPosMap("id-fullName");
												redisUtil.insert(dsName + CacheKeyEnum.POS.getName(), posMap, 60 * 5);
											}
											cacheMap = posMap;
											break;
										case "company":
										case "department":
											if (orgMap.size() == 0) {
												orgMap = organizeApi.getOrgMap("id-fullName","");
												redisUtil.insert(dsName + CacheKeyEnum.ORG.getName(), orgMap, 60 * 5);
											}
											cacheMap = orgMap;
											break;
										case "group":
											if (groupMap.size() == 0) {
												groupMap = groupApi.getGroupMap("id-fullName");
												redisUtil.insert(dsName + CacheKeyEnum.GROUP.getName(), groupMap, 60 * 5);
											}
											cacheMap = groupMap;
											break;
										case "user":
										default:
											if (userMap.size() == 0) {
												userMap = userApi.getUserMap("id-fullName");
												redisUtil.insert(dsName + CacheKeyEnum.USER.getName(), userMap, 60 * 5);
											}
											cacheMap = userMap;
											break;
									}
									valueJoin.add(Optional.ofNullable(cacheMap.get(id)).orElse("").toString());
								}
								dataMap.put(vModel, valueJoin.toString());
								break;
							//角色选择
							case ScipKeyConsts.ROLESELECT:
								if (roleMap.size() == 0) {
									roleMap = roleApi.getRoleMap("id-fullName");
									redisUtil.insert(dsName + CacheKeyEnum.ROLE.getName(), roleMap, 60 * 5);
								}
								String roleData = OnlinePublicUtils.getDataInMethod(roleMap, dataMap.get(swapVModel), isMultiple);
								dataMap.put(vModel, roleData);
								break;

							case ScipKeyConsts.GROUPSELECT:
								if (groupMap.size() == 0) {
									groupMap = groupApi.getGroupMap("id-fullName");
									redisUtil.insert(dsName + visualDevId + CacheKeyEnum.GROUP.getName(), groupMap, 60 * 5);
								}
								String groupData = OnlinePublicUtils.getDataInMethod(groupMap, dataMap.get(swapVModel), isMultiple);
								dataMap.put(vModel, groupData);
								break;

							//省市区联动
							case ScipKeyConsts.ADDRESS:
								String addressValue = String.valueOf(dataMap.get(swapVModel));
								if (OnlinePublicUtils.getMultiple(addressValue, MultipleControlEnum.MULTIPLE_JSON_TWO.getMultipleChar())) {
									String[][] data = JsonUtil.getJsonToBean(addressValue, String[][].class);
									List<String> addList = new ArrayList<>();
									for (String[] AddressData : data) {
										List<String> adList = new ArrayList<>();
										for (int i = 0; i < AddressData.length; i++) {
											String addressDatum = AddressData[i];
											String value = String.valueOf(proMapList.get(i).get(addressDatum));
											adList.add(value);
										}
										addList.add(String.join("/", adList));
									}
									dataMap.put(vModel, String.join(";", addList));
								} else if (OnlinePublicUtils.getMultiple(addressValue, MultipleControlEnum.MULTIPLE_JSON_ONE.getMultipleChar())) {
									List<String> proDataS = JsonUtil.getJsonToList(String.valueOf(dataMap.get(swapVModel)), String.class);
									List<String> adList = new ArrayList<>();
									for (int i = 0; i < proDataS.size(); i++) {
										String addressDatum = proDataS.get(i);
										String value = String.valueOf(proMapList.get(i).get(addressDatum));
										adList.add(value);
									}
									dataMap.put(vModel, String.join("/", adList));
								}
								break;
							//开关
							case ScipKeyConsts.SWITCH:
								String switchValue = String.valueOf(dataMap.get(swapVModel)).equals("1") ? swapDataVo.getActiveTxt() : swapDataVo.getInactiveTxt();
								dataMap.put(vModel, switchValue);
								break;

							case ScipKeyConsts.CASCADER:
							case ScipKeyConsts.RADIO:
							case ScipKeyConsts.CHECKBOX:
							case ScipKeyConsts.SELECT:
							case ScipKeyConsts.TREESELECT:
								DynamicNeedCache = swapDataVo.getConfig().getTemplateJson().size() == 0;

								String interfacelabel = swapDataVo.getProps() != null ? swapDataVo.getProps().getProps().getLabel() : swapDataVo.getConfig().getProps().getLabel();
								String interfaceValue = swapDataVo.getProps() != null ? swapDataVo.getProps().getProps().getValue() : swapDataVo.getConfig().getProps().getValue();
								String interfaceChildren = swapDataVo.getProps() != null ? Optional.ofNullable(swapDataVo.getProps().getProps().getChildren()).orElse("") : swapDataVo.getConfig().getProps().getChildren();
								if (DynamicNeedCache){
									if (OnlineDataTypeEnum.STATIC.getType().equals(dataType)) {
										redisKey = String.format("%s-%s-%s", visualDevId, swapDataVo.getVModel(), OnlineDataTypeEnum.STATIC.getType());
									} else if (dataType.equals(OnlineDataTypeEnum.DYNAMIC.getType())) {
										redisKey = String.format("%s-%s-%s-%s-%s-%s", dsName, OnlineDataTypeEnum.DYNAMIC.getType(), swapDataVo.getConfig().getPropsUrl(), interfaceValue, interfacelabel, interfaceChildren);
									} else {
										redisKey = String.format("%s-%s-%s", dsName, OnlineDataTypeEnum.DICTIONARY.getType(), swapDataVo.getConfig().getDictionaryType());
									}
									Map<String, Object> cascaderMap;
									if (dataType.equals(OnlineDataTypeEnum.DICTIONARY.getType())) {
										List<Map<String, Object>> checkBoxList = (List<Map<String, Object>>) localCache.get(redisKey);
										cascaderMap = OnlinePublicUtils.getDataMap(checkBoxList, swapDataVo);
									} else {
										cascaderMap = (Map<String, Object>) localCache.get(redisKey);
									}
									String s1 = OnlinePublicUtils.getDataInMethod(cascaderMap, dataMap.get(swapVModel), isMultiple);
									dataMap.put(vModel, s1);
								} else {
									List<TemplateJsonModel> templateJsonModels = JsonUtil.getJsonToList(swapDataVo.getConfig().getTemplateJson(), TemplateJsonModel.class);
									Map<String, String> paramMap = new HashMap<>();
									for (TemplateJsonModel templateJsonModel : templateJsonModels) {
										String relationField = templateJsonModel.getRelationField();
										if (StringUtil.isEmpty(relationField)){
											continue;
										}
										String Field = templateJsonModel.getField();
										Map<String, Object> currentOrginData= copyList.get(index);
										if(StringUtil.isNotEmpty(currentOrginData)) {
											paramMap.put(Field, String.valueOf(currentOrginData.get(relationField)));
										}else{
											paramMap.put(Field,String.valueOf(dataCopyMap.get(relationField)));
										}
									}
									List<Map<String, Object>> options = new ArrayList<>();
									Map<String, Object> dataInterfaceMap = new HashMap();
									ActionResult data = dataInterFaceApi.getDataInterfaceInfo(swapDataVo.getConfig().getPropsUrl(), paramMap);
									if (data != null && data.getData() != null) {
										List<Map<String, Object>> dataList = new ArrayList<>();
										if (data.getData() instanceof List) {
											dataList = (List<Map<String, Object>>) data.getData();
										}
										JSONArray dataAll = JsonUtil.getListToJsonArray(dataList);
										treeToList(interfacelabel, interfaceValue, interfaceChildren, dataAll, options);
										options.stream().forEach(o -> {
											dataInterfaceMap.put(String.valueOf(o.get(interfaceValue)), String.valueOf(o.get(interfacelabel)));
										});
									}
									String s1 = OnlinePublicUtils.getDataInMethod(dataInterfaceMap, dataMap.get(swapVModel), isMultiple);
									dataMap.put(vModel, s1);
								}
								break;
							case ScipKeyConsts.RELATIONFORM:
								//取关联表单数据 按绑定功能加字段区分数据
								redisKey = String.format("%s-%s-%s-%s-%s", dsName, ScipKeyConsts.RELATIONFORM, swapDataVo.getModelId(), swapDataVo.getRelationField(), dataMap.get(vModel));
								VisualdevModelDataInfoVO infoVO = null;
								if (localCache.containsKey(redisKey) || redisUtil.exists(redisKey)) {
									if (localCache.containsKey(redisKey)) {
										infoVO = (VisualdevModelDataInfoVO) localCache.get(redisKey);
									} else {
										infoVO = JSONObject.parseObject(String.valueOf(redisUtil.getString(redisKey)), VisualdevModelDataInfoVO.class);
										localCache.put(redisKey, infoVO);
									}
								} else {
									VisualdevEntity entity = visualdevService.getInfo(swapDataVo.getModelId());
									String keyId = String.valueOf(dataMap.get(swapVModel));
									if (!StringUtil.isEmpty(entity.getVisualTables()) && !OnlineDevData.TABLE_CONST.equals(entity.getVisualTables())) {
										infoVO = visualDevInfoService.getDetailsDataInfo(keyId, entity);
									} else {
										infoVO = visualdevModelDataService.infoDataChange(keyId, entity);
									}
									redisUtil.insert(redisKey, infoVO, 60 * 5);
									localCache.put(redisKey, infoVO);
								}
								if (infoVO != null) {
									Map<String, Object> formDataMap = JsonUtil.stringToMap(infoVO.getData());
									String relationField = swapDataVo.getRelationField();
									if (formDataMap!=null && formDataMap.size() > 0) {
										dataMap.put(vModel + "_id", dataMap.get(swapVModel));
										dataMap.put(vModel, formDataMap.get(relationField));
										dataDetailMap.put(vModel, formDataMap);
									}
								}
								break;
							case ScipKeyConsts.POPUPSELECT:
							case ScipKeyConsts.POPUPTABLESELECT:
								//是否联动
								List<TemplateJsonModel> templateJsonModels = JsonUtil.getJsonToList(swapDataVo.getTemplateJson(), TemplateJsonModel.class);
								DynamicNeedCache = templateJsonModels.size() == 0;
								redisKey = String.format("%s-%s-%s-%s-%s", dsName, OnlineDataTypeEnum.DYNAMIC.getType(), swapDataVo.getInterfaceId(), swapDataVo.getPropsValue(), swapDataVo.getRelationField());
								List<Map<String, Object>> mapList = new ArrayList<>();
								Map<String, Object> popMaps = new HashMap<>();
								ActionResult data = null;
								if (DynamicNeedCache){
									if (redisUtil.exists(redisKey)) {
										popMaps = redisUtil.getMap(redisKey);
									} else {
											data = dataInterFaceApi.getDataInterfaceInfo(swapDataVo.getInterfaceId());
									}
								}else{
									Map<String, String> paramMap = new HashMap<>();
									for (TemplateJsonModel templateJsonModel : templateJsonModels) {
										String relationField = templateJsonModel.getRelationField();
										if (StringUtil.isEmpty(relationField)){
											continue;
										}
										String Field = templateJsonModel.getField();
										Map<String, Object> currentOrginData= copyList.get(index);
										if(StringUtil.isNotEmpty(currentOrginData)) {
											paramMap.put(Field, String.valueOf(currentOrginData.get(relationField)));
										}else{
											paramMap.put(Field,String.valueOf(dataCopyMap.get(relationField)));
										}
										//paramMap.put(Field,String.valueOf(dataCopyMap.get(relationField)));
									}
									data = dataInterFaceApi.getDataInterfaceInfo(swapDataVo.getInterfaceId(), paramMap);
								}
								if (data != null && data.getData() != null) {
									if (data.getData() instanceof List) {
										mapList = (List<Map<String, Object>>) data.getData();
									}
								}
								String value = String.valueOf(dataMap.get(swapVModel));
								StringJoiner stringJoiner =new StringJoiner(",");
								List<String> popList = new ArrayList<>();
								if (value.startsWith("[")){
									 popList = JsonUtil.getJsonToList(value, String.class);
								} else {
									popList.add(value);
								}
								for (String va : popList){
									if (popMaps.size()>0){
										stringJoiner.add(String.valueOf(popMaps.get(va)));
									}else {
										Map<String, Object> PopMap = mapList.stream().filter(map -> map.get(swapDataVo.getPropsValue()).equals(va)).findFirst().orElse(new HashMap<>());
										if (PopMap.size() > 0) {
											dataMap.put(vModel + "_id", dataMap.get(swapVModel));
											stringJoiner.add(String.valueOf(PopMap.get(swapDataVo.getRelationField())));
											dataDetailMap.put(vModel, PopMap);
										}
									}
								}
								dataMap.put(vModel,String.valueOf(stringJoiner));
								break;
							case ScipKeyConsts.MODIFYTIME:
							case ScipKeyConsts.CREATETIME:
							case ScipKeyConsts.DATE:
								//判断是否为时间戳格式
								Object dateObj = dataMap.get(swapVModel);
								LocalDateTime dateTime = null;
								if(dateObj instanceof LocalDateTime){
									dateTime = (LocalDateTime) dateObj;
								}else if(dateObj instanceof Timestamp){
									dateTime = ((Timestamp) dateObj).toLocalDateTime();
								}else {
									dateTime = LocalDateTimeUtil.of(DateUtil.parse(dateObj.toString()));
								}
								String format = swapDataVo.getFormat() != null ? swapDataVo.getFormat() : swapDataVo.getType() != null && swapDataVo.getType().equals(ScipKeyConsts.DATE) ? "yyyy-MM-dd" : "yyyy-MM-dd HH:mm:ss";
								DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern(format);
								String date = dateTimeFormatter.format(dateTime);
								dataMap.put(vModel, date);
								break;
							case ScipKeyConsts.SLIDER:
								dataMap.put(vModel, dataMap.get(vModel) != null ? Integer.parseInt(String.valueOf(dataMap.get(vModel))) : null);
								break;

							case ScipKeyConsts.UPLOADFZ:
							case ScipKeyConsts.UPLOADIMG:
								List<Map<String, Object>> fileList = JsonUtil.getJsonToListMap(String.valueOf(dataMap.get(vModel)));
								dataMap.put(vModel, fileList);
								break;
							case ScipKeyConsts.CHILD_TABLE:
								List<FieLdsModel> childrens = swapDataVo.getConfig().getChildren();
								List<Map<String, Object>> childList = (List<Map<String, Object>>) dataMap.get(swapDataVo.getVModel());
								List<Map<String, Object>> swapList = getSwapList(childList, childrens, visualDevId, inlineEdit, codeList);
								dataMap.put(swapDataVo.getVModel(), swapList);
								break;
							default:
								dataMap.put(vModel, dataMap.get(swapVModel));
								break;
						}
						//转换数据接口的数据
//						if (dataType != null) {
//							String label = swapDataVo.getProps() != null ? swapDataVo.getProps().getProps().getLabel() : swapDataVo.getConfig().getProps().getLabel();
//							String value = swapDataVo.getProps() != null ? swapDataVo.getProps().getProps().getValue() : swapDataVo.getConfig().getProps().getValue();
//							String children = swapDataVo.getProps() != null ? Optional.ofNullable(swapDataVo.getProps().getProps().getChildren()).orElse("") : swapDataVo.getConfig().getProps().getChildren();
//							if (swapDataVo.getConfig().getScipKey().equals(ScipKeyConsts.POPUPSELECT) || swapDataVo.getConfig().getScipKey().equals(ScipKeyConsts.POPUPTABLESELECT)) {
//								label = swapDataVo.getRelationField();
//								value = swapDataVo.getPropsValue();
//							}
//							if (!scipKey.equals(ScipKeyConsts.POPUPTABLESELECT) && !scipKey.equals(ScipKeyConsts.POPUPSELECT)) {
//								//静态数据
//								if (dataType.equals(OnlineDataTypeEnum.STATIC.getType())) {
//									redisKey = String.format("%s-%s-%s", visualDevId, swapDataVo.getVModel(), OnlineDataTypeEnum.STATIC.getType());
//									Map<String, Object> staticMap = (Map<String, Object>) localCache.get(redisKey);
//									String s = OnlinePublicUtils.getDataInMethod(staticMap, dataMap.get(swapVModel), isMultiple);
//									dataMap.put(vModel, s);
//									//远端数据
//								} else if (dataType.equals(OnlineDataTypeEnum.DYNAMIC.getType())) {
//									DynamicNeedCache = swapDataVo.getConfig().getTemplateJson().size() == 0;
//									if (DynamicNeedCache){
//										//非级联属性把上一步缓存的接口数据Key的child字段删除
//										redisKey =  String.format("%s-%s-%s-%s-%s-%s", dsName, OnlineDataTypeEnum.DYNAMIC.getType(), swapDataVo.getConfig().getPropsUrl(), value, label, children);
//										Map<String, Object> dynamicMap = (Map<String, Object>) localCache.get(redisKey);
//										String s = OnlinePublicUtils.getDataInMethod(dynamicMap, dataMap.get(swapVModel), isMultiple);
//										dataMap.put(vModel, s);
//									}
//									//数据字典
//								}
////								else if (dataType.equals(OnlineDataTypeEnum.DICTIONARY.getType())) {
////									redisKey = String.format("%s-%s-%s", dsName, OnlineDataTypeEnum.DICTIONARY.getType(), swapDataVo.getConfig().getDictionaryType());
////									Object dicObj = localCache.get(redisKey);
////									List<Map<String, Object>> dictionaryList;
////									if (dicObj instanceof String) {
////										dictionaryList = JsonUtil.getJsonToListMap(String.valueOf(localCache.get(redisKey)));
////									} else {
////										dictionaryList = (List<Map<String, Object>>) dicObj;
////									}
////									Map<String, Object> dataInterfaceMap = OnlinePublicUtils.getDataMap(dictionaryList, swapDataVo);
////									String s = OnlinePublicUtils.getDataInMethod(dataInterfaceMap, dataMap.get(swapVModel), isMultiple);
////									dataMap.put(vModel, s);
////								}
//							}
//						}
					}
					//二维码 条形码最后处理
					swapCodeDataInfo(codeList, dataMap, dataCopyMap);
					//关联选择属性
					if (dataDetailMap.size() > 0) {
						getDataAttr(swapDataVoList, dataMap, dataDetailMap);
					}
				} catch (Exception e) {
					e.printStackTrace();
					log.error("在线开发转换数据错误:" + e.getMessage());
				}
				index++;
			}
		}
		if (inlineEdit) {
			for (Map<String, Object> map : list) {
				//行内编辑过滤子表
				swapDataVoList = swapDataVoList.stream().filter(s -> !s.getVModel().contains("tableField")).collect(Collectors.toList());
				onlineDevInfoUtils.getInitLineData(swapDataVoList, map);
			}
		}
		return list;
	}



	/**
	 * 保存需要转换的数据到redis(系统控件)
	 *
	 * @param swapDataVoList
	 * @param visualDevId
	 * @param localCache
	 */
	public void sysNeedSwapData(List<FieLdsModel> swapDataVoList, String visualDevId, Map<String, Object> localCache) {
		//公共数据
		String dsName = Optional.ofNullable(DataSourceContextHolder.getDatasourceId()).orElse("");

		String redisKey;
		try {
			for (FieLdsModel swapDataVo : swapDataVoList) {
				String scipKey = swapDataVo.getConfig().getScipKey();
				String dataType = swapDataVo.getConfig().getDataType();
				switch (scipKey) {
					case ScipKeyConsts.CHILD_TABLE:
						List<FieLdsModel> children = swapDataVo.getConfig().getChildren();
						sysNeedSwapData(children, visualDevId, localCache);
						break;
					default:
						break;
				}
				if (dataType != null) {
					//数据接口的数据存放
					String label = swapDataVo.getProps()!=null ? swapDataVo.getProps().getProps().getLabel() : swapDataVo.getConfig().getProps().getLabel();
					String value =  swapDataVo.getProps()!=null ? swapDataVo.getProps().getProps().getValue() : swapDataVo.getConfig().getProps().getValue();
					String children = swapDataVo.getProps()!=null ? Optional.ofNullable(swapDataVo.getProps().getProps().getChildren()).orElse("") : swapDataVo.getConfig().getProps().getChildren();
					List<Map<String, Object>> options = new ArrayList<>();
					if (swapDataVo.getConfig().getScipKey().equals(ScipKeyConsts.POPUPSELECT) || swapDataVo.getConfig().getScipKey().equals(ScipKeyConsts.POPUPTABLESELECT) ){
						label = swapDataVo.getRelationField();
						value = swapDataVo.getPropsValue();
					}
					Map<String, String> dataInterfaceMap = new HashMap<>(16);
					String finalValue = value;
					String finalLabel = label;
					//静态数据
					if (dataType.equals(OnlineDataTypeEnum.STATIC.getType())) {
						redisKey = String.format("%s-%s-%s", visualDevId, swapDataVo.getVModel(), OnlineDataTypeEnum.STATIC.getType());
						if (!redisUtil.exists(redisKey)) {
							if (swapDataVo.getOptions() != null) {
								options = JsonUtil.getJsonToListMap(swapDataVo.getOptions());
								JSONArray data = JsonUtil.getListToJsonArray(options);
								getOptions(label, value, children, data, options);
							} else {
								options = JsonUtil.getJsonToListMap(swapDataVo.getSlot().getOptions());
							}
							options.stream().forEach(o -> {
								dataInterfaceMap.put(String.valueOf(o.get(finalValue)), String.valueOf(o.get(finalLabel)));
							});
							redisUtil.insert(redisKey, dataInterfaceMap, 60 * 5);
							if (!localCache.containsKey(redisKey)) {
								localCache.put(redisKey, dataInterfaceMap);
							}
						} else {
							if (!localCache.containsKey(redisKey)) {
								localCache.put(redisKey, redisUtil.getMap(redisKey));
							}
						}
					}
					//远端数据
					if (dataType.equals(OnlineDataTypeEnum.DYNAMIC.getType())) {
						//联动状态下不做缓存
						boolean dynamicIsNeedCache = swapDataVo.getConfig().getTemplateJson().size()==0;
						if (dynamicIsNeedCache){
							redisKey =  String.format("%s-%s-%s-%s-%s-%s", dsName, OnlineDataTypeEnum.DYNAMIC.getType(), swapDataVo.getConfig().getPropsUrl(), value, label, children);
							if (!redisUtil.exists(redisKey)) {
								ActionResult data = dataInterFaceApi.getDataInterfaceInfo(swapDataVo.getConfig().getPropsUrl());
								if (data != null && data.getData() != null) {
									List<Map<String, Object>> dataList = new ArrayList<>();
									if (data.getData() instanceof List) {
										dataList = (List<Map<String, Object>>) data.getData();
//									}
								}
//								else if (data.getData() instanceof List) {
//									dataList = (List<Map<String, Object>>) data.getData();
//								}
								JSONArray dataAll = JsonUtil.getListToJsonArray(dataList);
								treeToList(label, value, children, dataAll, options);
								options.stream().forEach(o -> {
									dataInterfaceMap.put(String.valueOf(o.get(finalValue)), String.valueOf(o.get(finalLabel)));
								});
								redisUtil.insert(redisKey, dataInterfaceMap, 60 * 5);
								if (!localCache.containsKey(redisKey)) {
									localCache.put(redisKey, dataInterfaceMap);
								}
							}
						} else {
							if (!localCache.containsKey(redisKey)) {
								localCache.put(redisKey, redisUtil.getMap(redisKey));
							}
						}
					}
					}
					//数据字典
					if (dataType.equals(OnlineDataTypeEnum.DICTIONARY.getType())) {
						redisKey = String.format("%s-%s-%s", dsName, OnlineDataTypeEnum.DICTIONARY.getType(), swapDataVo.getConfig().getDictionaryType());
						if (!redisUtil.exists(redisKey)) {
							List<DictionaryDataEntity> list = dictionaryDataApi.getDicList(swapDataVo.getConfig().getDictionaryType());
							options = list.stream().map(dic -> {
								Map<String, Object> dictionaryMap = new HashMap<>(16);
								dictionaryMap.put("id", dic.getId());
								dictionaryMap.put("enCode", dic.getEnCode());
								dictionaryMap.put("fullName", dic.getFullName());
								return dictionaryMap;
							}).collect(Collectors.toList());
							String dictionaryData = JsonUtil.getObjectToString(options);
							redisUtil.insert(redisKey, dictionaryData, 60 * 5);
							localCache.put(redisKey, options);
						} else {
							if (!localCache.containsKey(redisKey)) {
								String dictionaryStringData = redisUtil.getString(redisKey).toString();
								localCache.put(redisKey, JsonUtil.getJsonToListMap(dictionaryStringData));
							}
						}
					}
				}
			}
		} catch (Exception e) {
			log.error("在线开发转换数据异常:" + e.getMessage());
			e.printStackTrace();
		}
	}


	private List<Map<String, String>> fillProMap(String dsName) {
		List<Map<String, String>> proMapList = new ArrayList<>();
		//分级存储
		for (int i = 1; i <= 4; i++) {
			String redisKey = String.format("%s-%s-%d", dsName, "province", i);
			if (!redisUtil.exists(redisKey)) {
				List<ProvinceEntity> provinceEntityList = areaApi.getProListBytype(String.valueOf(i));
				Map<String, String> provinceMap = new HashMap<>(16);
				provinceEntityList.stream().forEach(p -> provinceMap.put(p.getId(), p.getFullName()));
				proMapList.add(provinceMap);
				redisUtil.insert(redisKey, provinceMap, RedisUtil.CAHCEWEEK);
			}
		}
		return proMapList;
	}

	/**
	 * 级联递归
	 *
	 * @param value
	 * @param label
	 * @param children
	 * @param data
	 * @param result
	 */
	private static void treeToList(String value, String label, String children, JSONArray data, List<Map<String, Object>> result) {
		for (int i = 0; i < data.size(); i++) {
			JSONObject ob = data.getJSONObject(i);
			Map<String, Object> tree = new HashMap<>(16);
			tree.put(value, String.valueOf(ob.get(value)));
			tree.put(label, String.valueOf(ob.get(label)));
			result.add(tree);
			if (ob.get(children) != null) {
				JSONArray childArray = ob.getJSONArray(children);
				treeToList(value, label, children, childArray, result);
			}
		}
	}

	/**
	 * 递归查询
	 *
	 * @param label
	 * @param value
	 * @param Children
	 * @param data
	 * @param options
	 */
	public static void getOptions(String label, String value, String Children, JSONArray data, List<Map<String, Object>> options) {
		for (int i = 0; i < data.size(); i++) {
			JSONObject ob = data.getJSONObject(i);
			Map<String, Object> tree = new HashMap<>(16);
			tree.put(value, String.valueOf(ob.get(value)));
			tree.put(label, String.valueOf(ob.get(label)));
			options.add(tree);
			if (ob.get(Children) != null) {
				JSONArray childrenArray = ob.getJSONArray(Children);
				getOptions(label, value, Children, childrenArray, options);
			}
		}
	}

	/**
	 * 生成关联属性（弹窗选择属性,关联表单属性）
	 *
	 * @param fieLdsModelList
	 * @param dataMap
	 * @param dataDetailMap
	 */
	private static void getDataAttr(List<FieLdsModel> fieLdsModelList, Map<String, Object> dataMap, Map<String, Map<String, Object>> dataDetailMap) {
		for (FieLdsModel fieLdsModel : fieLdsModelList) {
			if (ObjectUtil.isEmpty(fieLdsModel)) {
				continue;
			}
			ConfigModel config = fieLdsModel.getConfig();
			String scipKey = config.getScipKey();
			if (scipKey.equals(ScipKeyConsts.RELATIONFORM_ATTR) || scipKey.equals(ScipKeyConsts.POPUPSELECT_ATTR)) {
				//展示数据 ? 存储数据
				boolean isShow = config.getIsStorage() == 1;
				if (isShow) {
					String relationField = fieLdsModel.getRelationField();
					String showField = fieLdsModel.getShowField();
					Map<String, Object> formDataMap = dataDetailMap.get(relationField);
					if (formDataMap != null) {
						dataMap.put(relationField + "_" + showField, formDataMap.get(showField));
					}
				}
			}
		}
	}


	/**
	 * 二维码 条形码详情数据
	 *
	 * @param codeList    控件集合
	 * @param swapDataMap 转换后的数据
	 * @param dataMap     转换前
	 * @return
	 */
	public static void swapCodeDataInfo(List<FormModel> codeList, Map<String, Object> swapDataMap, Map<String, Object> dataMap) {
		for (FormModel formModel : codeList) {
			String scipKey = formModel.getConfig().getScipKey();
			if (scipKey.equals(ScipKeyConsts.QR_CODE) || scipKey.equals(ScipKeyConsts.BARCODE)) {
				String codeDataType = formModel.getDataType();
				if (OnlineDataTypeEnum.RELATION.getType().equals(codeDataType)) {
					String relationFiled = formModel.getRelationField();
					if (StringUtil.isNotEmpty(relationFiled)) {
						Object relationValue = dataMap.get(relationFiled);
						if (ObjectUtil.isNotEmpty(relationValue)) {
							swapDataMap.put(relationFiled + "_id", relationValue);
						}
					}
				}
			}
		}
	}

	public ExcelImportModel createExcelData(List<Map<String, Object>> dataList, VisualDevJsonModel visualJsonModel) {
		UserInfo userInfo = UserProvider.getUser();
		UserEntity userEntity = userApi.getInfoById(userInfo.getUserId());
		ExcelImportModel excelImportModel = new ExcelImportModel();
		DbLinkEntity linkEntity = dataSourceApi.getInfo(visualJsonModel.getDbLinkId());
		//是否开启并发锁
		Boolean concurrency = false;
		Integer primaryKeyPolicy = visualJsonModel.getFormData().getPrimaryKeyPolicy();
		if (visualJsonModel.getFormData().getConcurrencyLock()) {
			concurrency = true;
		}

		String uploaderTemplateJson = visualJsonModel.getColumnData().getUploaderTemplateJson();
		UploaderTemplateModel uploaderTemplateModel = JsonUtil.getJsonToBean(uploaderTemplateJson, UploaderTemplateModel.class);
		String dataType = uploaderTemplateModel.getDataType();
		ImportFormCheckUniqueModel uniqueModel = new ImportFormCheckUniqueModel();
		uniqueModel.setMain(true);
		uniqueModel.setUpdate(dataType.equals("2"));
		uniqueModel.setPrimaryKeyPolicy(primaryKeyPolicy);

		DataModel dataModel = DataModel.builder().dataNewMap(null).fieLdsModelList(visualJsonModel.getFormListModels())
				.tableModelList(visualJsonModel.getVisualTables()).mainId(null).link(linkEntity).userEntity(userEntity)
				.concurrencyLock(concurrency).primaryKeyPolicy(primaryKeyPolicy).build();

		Map<String, Object> localCache = new HashMap<>();

		//读取系统控件 所需编码 id
		Map<String, Object> depMap = organizeApi.getOrgMap("encode-name-id","department");
		localCache.put("_dep_map", depMap);
		Map<String, Object> comMap = organizeApi.getOrgMap("fullName-id","");
		localCache.put("_com_map", comMap);
		Map<String, Object> posMap = positionApi.getPosMap("fullName-id");
		localCache.put("_pos_map", posMap);
		Map<String, Object> userMap = userApi.getUserMap("fullName-id");
		localCache.put("_user_map", userMap);
		Map<String, Object> roleMap = roleApi.getRoleMap("fullName-id");
		localCache.put("_role_map", roleMap);
		Map<String, Object> groupMap = groupApi.getGroupMap("fullName-id");
		localCache.put("_group_map", groupMap);


		List<Map<String, Object>> failResult = new ArrayList<>();

		try {
			DynamicDataSourceUtil.switchToDataSource(linkEntity);
			@Cleanup Connection connection = DynamicDataSourceUtil.getCurrentConnection();
			uniqueModel.setConnection(connection);
			for (Map<String, Object> data : dataList) {
				Map<String, Object> resultMap = new HashMap<>(data);
				StringJoiner errInfo = new StringJoiner(",");
				Map<String, Object> errorMap = new HashMap<>(data);
				boolean hasError = this.checkExcelData(visualJsonModel.getFormListModels(),
						data, localCache, resultMap, errInfo, errorMap, uniqueModel);
				if (hasError) {
					failResult.add(errorMap);
				} else {
					dataModel.setDataNewMap(resultMap);
					if (StringUtil.isNotEmpty(uniqueModel.getId())){
						dataModel.setMainId(uniqueModel.getId());
						flowFormDataApi.update(dataModel);
					} else {
						String mainId = RandomUtil.uuId();
						dataModel.setMainId(mainId);
						flowFormDataApi.save(dataModel);
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DynamicDataSourceUtil.clearSwitchDataSource();
		}
		excelImportModel.setFnum(failResult.size());
		excelImportModel.setSnum(dataList.size() - failResult.size());
		excelImportModel.setResultType(failResult.size() > 0 ? 1 : 0);
		excelImportModel.setFailResult(failResult);

		return excelImportModel;
	}


	private boolean checkExcelData(List<FieLdsModel> modelList, Map<String, Object> data,
																 Map<String, Object> localCache, Map<String, Object> insMap,
																 StringJoiner errInfo, Map<String, Object> errorMap, ImportFormCheckUniqueModel uniqueModel) throws Exception {

		UserInfo userInfo = UserProvider.getUser();
		UserEntity userEntity = userApi.getInfoById(userInfo.getUserId());

		//读取系统控件 所需编码 id
		Map<String, Object> depMap = (Map<String, Object>) localCache.get("_dep_map");
		Map<String, Object> comMap = (Map<String, Object>) localCache.get("_com_map");
		Map<String, Object> posMap = (Map<String, Object>) localCache.get("_pos_map");
		Map<String, Object> userMap = (Map<String, Object>) localCache.get("_user_map");
		Map<String, Object> roleMap = (Map<String, Object>) localCache.get("_role_map");
		Map<String, Object> groupMap = (Map<String, Object>) localCache.get("_group_map");

		//异常数据
		for (FieLdsModel swapDataVo : modelList) {
			try {
				String scipKey = swapDataVo.getConfig().getScipKey();
				Object valueO = data.get(swapDataVo.getVModel());
				if (valueO == null || "null".equals(valueO)) {
					continue;
				}
				String value = String.valueOf(valueO);
				if (StringUtil.isEmpty(value)){
					continue;
				}
				Boolean multiple = swapDataVo.getMultiple();
				if (ScipKeyConsts.CHECKBOX.equals(scipKey)){
					multiple = true;
				}
				String label = swapDataVo.getConfig().getLabel();
				boolean valueMul = value.contains(",");
				value = value.trim();
				List<String> valueList = valueMul ? Arrays.asList(value.split(",")) : new ArrayList<>();
				if (!valueMul) {
					valueList.add(value);
				}
				List<String> ableDepIds = swapDataVo.getAbleDepIds() != null ? JsonUtil.getJsonToList(swapDataVo.getAbleDepIds(),String.class) : new ArrayList<>();
				List<String> ableGroupIds = swapDataVo.getAbleGroupIds() != null ? JsonUtil.getJsonToList(swapDataVo.getAbleGroupIds(),String.class) : new ArrayList<>();
				List<String> ablePosIds = swapDataVo.getAblePosIds() != null ? JsonUtil.getJsonToList(swapDataVo.getAblePosIds(),String.class) : new ArrayList<>();
				List<String> ableRoleIds = swapDataVo.getAbleRoleIds() != null ? JsonUtil.getJsonToList(swapDataVo.getAbleRoleIds(),String.class) : new ArrayList<>();
				List<String> ableUserIds = swapDataVo.getAbleUserIds() != null ? JsonUtil.getJsonToList(swapDataVo.getAbleUserIds(),String.class) : new ArrayList<>();
				List<String> ableIds = swapDataVo.getAbleIds() != null ? JsonUtil.getJsonToList(swapDataVo.getAbleIds(),String.class) : new ArrayList<>();

				String dataType = swapDataVo.getConfig().getDataType();
				OnlineCusCheckModel cusCheckModel = new OnlineCusCheckModel();
				cusCheckModel.setAbleDepIds(ableDepIds);
				cusCheckModel.setAbleGroupIds(ableGroupIds);
				cusCheckModel.setAblePosIds(ablePosIds);
				cusCheckModel.setAbleRoleIds(ableRoleIds);
				cusCheckModel.setAbleUserIds(ableUserIds);
				cusCheckModel.setControlType(scipKey);
				List<String> dataList;
				switch (scipKey) {
					/**
					 * 高级控件
					 */
					case ScipKeyConsts.COMSELECT:
						boolean comErrorHapen = false;
						if (!multiple) {
							if (valueList.size() > 1) {
								comErrorHapen = true;
								errInfo.add(label + "非多选");
							}
						}
						if (!comErrorHapen){
							boolean comvalueErroHappen = false;
							List<List<String>> comTwoList = new ArrayList<>();
							List<String> comOneList = new ArrayList<>();
							for (String comValue : valueList){
								String[] split = comValue.split("/" );
								List<String> comIdList = new ArrayList<>();
								for (String comId : split){
									Object o = comMap.get(comId);
									if (o!= null){
										comIdList.add(o.toString());
									} else {
										comvalueErroHappen = true;
										break;
									}
								}
								comOneList.addAll(comIdList);
								comTwoList.add(comIdList);
							}
							if (comvalueErroHappen) {
								errInfo.add(label + "值不正确");
							} else {
								insMap.put(swapDataVo.getVModel(), !multiple ? JsonUtil.getObjectToString(comOneList): JsonUtil.getObjectToString(comTwoList));
							}
						}
						break;
					case ScipKeyConsts.DEPSELECT:
						dataList = checkOptionsControl(multiple, insMap, swapDataVo.getVModel(), label, depMap, valueList, errInfo);
						if (dataList.size() == valueList.size() && swapDataVo.getSelectType().equals("custom")){
							cusCheckModel.setDataList(dataList);
							checkCustomControl(cusCheckModel,errInfo,label);
						}
						break;
					case ScipKeyConsts.POSSELECT:
						dataList = checkOptionsControl(multiple, insMap, swapDataVo.getVModel(), label, posMap, valueList, errInfo);
						if (dataList.size() == valueList.size() && swapDataVo.getSelectType().equals("custom")){
							cusCheckModel.setDataList(dataList);
							checkCustomControl(cusCheckModel,errInfo,label);
						}
						break;
					case ScipKeyConsts.USERSELECT:
						dataList = checkOptionsControl(multiple, insMap, swapDataVo.getVModel(), label, userMap, valueList, errInfo);
						if (dataList.size()== valueList.size() && swapDataVo.getSelectType().equals("custom")){
							cusCheckModel.setDataList(dataList);
							checkCustomControl(cusCheckModel,errInfo,label);
						}
						break;
					case ScipKeyConsts.CUSTOMUSERSELECT:
						boolean cusUserErrorHapen = false;
						if (!multiple) {
							//非多选填入多选值
							if (valueList.size() > 1) {
								cusUserErrorHapen = true;
								errInfo.add(label + "非多选");
							}
						}
						if (!cusUserErrorHapen) {
							boolean cusUserErrorHapen1 = false;
							List<String> cusUserList = new ArrayList<>();
							for (String va : valueList) {
								String type = null;
								String id = null;
								if (groupMap.get(va) != null) {
									type = "group";
									id = groupMap.get(va).toString();
								} else if (roleMap.get(va) != null) {
									type = "role";
									id = roleMap.get(va).toString();
								} else if (depMap.get(va) != null) {
									type = "department";
									id = depMap.get(va).toString();
								} else if (comMap.get(va) != null) {
									type = "company";
									id = comMap.get(va).toString();
								} else if (posMap.get(va) != null) {
									type = "position";
									id = posMap.get(va).toString();
								} else if (userMap.get(va) != null) {
									type = "user";
									id = userMap.get(va).toString();
								}
								if (type == null && id == null) {
									cusUserErrorHapen1 = true;
								} else {
									String lastCusId = id + "--" + type;
									if(ableIds.size() >0){
										if (ableIds.contains(lastCusId)){
											cusUserList.add(lastCusId);
										} else {
											errInfo.add(label + "值超出自定义范围");
										}
									} else {
										cusUserList.add(lastCusId);
									}
								}
							}
							if (cusUserErrorHapen1) {
								errInfo.add(label + "值不正确");
							} else {
								insMap.put(swapDataVo.getVModel(), !multiple ? cusUserList.get(0) : JsonUtil.getObjectToString(cusUserList));
							}
						}
						break;
					case ScipKeyConsts.ROLESELECT:
						checkOptionsControl(multiple, insMap, swapDataVo.getVModel(), label, roleMap, valueList, errInfo);
						break;
					case ScipKeyConsts.GROUPSELECT:
						checkOptionsControl(multiple, insMap, swapDataVo.getVModel(), label, groupMap, valueList, errInfo);
						break;
					case ScipKeyConsts.ADDRESS:
						boolean addressErrorHapen = false;
						if (!multiple) {
							//非多选填入多选值
							if (valueList.size() > 1) {
								addressErrorHapen = true;
								errInfo.add(label + "非多选");
							}
						}
						if (!addressErrorHapen) {
							boolean addressErrorHapen1 = false;
							valueList = Arrays.asList(value.split(","));
							List<String[]> addresss = new ArrayList<>();
							List<String> addressList1= new ArrayList<>();
							for (String va : valueList) {
								String[] addressSplit = va.split("/");
								if (addressSplit.length!=swapDataVo.getLevel()+1){
									addressErrorHapen1 = true;
								}
								List<String> addressJoined = new ArrayList<>();
								List<String> addressParentID = new ArrayList<>();
								for (String add : addressSplit) {
									ProvinceEntity PRO = areaApi.getProListBytype(add, addressParentID);
									if (PRO == null) {
										addressErrorHapen1 = true;
									} else {
										addressJoined.add(PRO.getId());
										addressParentID.add(PRO.getId());
									}
								}
								addressList1.addAll(addressJoined);
								addresss.add(addressJoined.toArray(new String[addressJoined.size()]));
							}
							if (addressErrorHapen1) {
								errInfo.add(label + "值不正确");
							} else {
								insMap.put(swapDataVo.getVModel(), multiple ? JsonUtil.getObjectToString(addresss) : JsonUtil.getObjectToString(addressList1));
							}
						}
						break;
					/**
					 * 系统控件
					 */
					case ScipKeyConsts.CURRORGANIZE:
						List<UserRelationEntity> OrgRelations = userRelationApi.getList(userInfo.getUserId(), PermissionConst.ORGANIZE);
//						String currentOrgValue = userEntity.getOrganizeId();
//						if (!"all".equals(swapDataVo.getShowLevel())) {
//							OrganizeEntity organizeInfo = organizeService.getInfo(userEntity.getOrganizeId());
//							if ("company".equals(organizeInfo.getCategory())) {
//								currentOrgValue = null;
//							}
//						}
						insMap.put(swapDataVo.getVModel(), OrgRelations.size()>0 ? OrgRelations.get(0).getObjectId() : null);
						break;
					case ScipKeyConsts.CURRDEPT:
						List<UserRelationEntity> depUserRelations = userRelationApi.getList(userInfo.getUserId(), PermissionConst.DEPARTMENT);
						insMap.put(swapDataVo.getVModel(), depUserRelations.size() >0 ? depUserRelations.get(0).getObjectId() : null);
						break;
					case ScipKeyConsts.CREATEUSER:
						insMap.put(swapDataVo.getVModel(), userEntity.getId());
						break;
					case ScipKeyConsts.CREATETIME:
						insMap.put(swapDataVo.getVModel(), DateUtil.now());
						break;
					case ScipKeyConsts.MODIFYTIME:
						break;
					case ScipKeyConsts.MODIFYUSER:
						break;
					case ScipKeyConsts.CURRPOSITION:
						insMap.put(swapDataVo.getVModel(), userEntity.getPositionId());
						break;
					case ScipKeyConsts.BILLRULE:
						String billNo = "";
						try {
							String rule = swapDataVo.getConfig().getRule();
							billNo = billRuleApi.getBillNumber(rule).getData();
						} catch (Exception e) {
							log.error("导入excel:获取单据失败");
						}
						insMap.put(swapDataVo.getVModel(), billNo);
						break;
					/**
					 * 基础控件
					 */
					case ScipKeyConsts.SWITCH:
						String activeTxt = swapDataVo.getActiveTxt();
						String inactiveTxt = swapDataVo.getInactiveTxt();
						if (value.equals(activeTxt)) {
							insMap.put(swapDataVo.getVModel(), 1);
						} else if (value.equals(inactiveTxt)) {
							insMap.put(swapDataVo.getVModel(), 0);
						} else {
							errInfo.add(label + "值不正确");
						}
						break;
					case ScipKeyConsts.SLIDER:
					case ScipKeyConsts.RATE:
						Integer Ivalue = Integer.valueOf(value);
						boolean errorHapen = false;
						if (swapDataVo.getMin()!= null){
							errorHapen = Ivalue < swapDataVo.getMin();
						}
						if (!errorHapen){
							if (swapDataVo.getMax()!= null){
								errorHapen = Ivalue > swapDataVo.getMax();
							}
						}
						if (errorHapen){
							errInfo.add(label + "值不正确");
						}
						break;
					case ScipKeyConsts.COM_INPUT:
						Boolean unique = swapDataVo.getConfig().getUnique();
						boolean comInputError = false;
						if (unique){
							String tableName = Optional.ofNullable(swapDataVo.getConfig().getRelationTable()).orElse(swapDataVo.getConfig().getTableName());
							//验证唯一
							SqlTable sqlTable = SqlTable.of(tableName);
							TableModel mainTable = new TableModel();
							mainTable.setTable(tableName);
							String key = onlineDevDbUtil.getKey(uniqueModel.getConnection(), mainTable, uniqueModel.getPrimaryKeyPolicy());
							SelectStatementProvider render = SqlBuilder.select(sqlTable.column(swapDataVo.getVModel()), sqlTable.column(key))
									.from(sqlTable).where(sqlTable.column(swapDataVo.getVModel()), SqlBuilder.isEqualTo(value)).build().render(RenderingStrategies.MYBATIS3);
							List<Map<String, Object>> mapList = vsiaulDevDataMapper.selectManyMappedRows(render);
							int count = mapList.size();
							if (count > 0) {
								//是否开启支持导入数据更新
								if (uniqueModel.isUpdate()){
									//是否主表
									if (uniqueModel.isMain()){
										Map<String, Object> map = mapList.get(0);
										uniqueModel.setId(map.get(key).toString());
									}
								}else {
									comInputError = true;
									errInfo.add(label +"字段数据重复无法进行导入");
								}
							}
						}
						//验证正则
						if (StringUtil.isNotEmpty(swapDataVo.getConfig().getRegList())) {
							List<RegListModel> regList = JsonUtil.getJsonToList(swapDataVo.getConfig().getRegList(), RegListModel.class);
							for (RegListModel regListModel : regList) {
								boolean matches = value.matches(regListModel.getPattern());
								if (matches) {
									comInputError = true;
									errInfo.add(label + regListModel.getMessage());
								}
							}
						}
						if (!comInputError) {
							insMap.put(swapDataVo.getVModel(), value);
						}
						break;
					case ScipKeyConsts.TIME:
						insMap.put(swapDataVo.getVModel(), value);
						break;
					case ScipKeyConsts.DATE:
//						String format = swapDataVo.getFormat();
//						value = DateUtil.format(new Date(Long.valueOf(String.valueOf(value))), format);
						insMap.put(swapDataVo.getVModel(), value);
						break;
					/**
					 * 子表
					 */
					case ScipKeyConsts.CHILD_TABLE:
						StringJoiner childJoiner = new StringJoiner(",");
						List<Map<String, Object>> childTable = new ArrayList<>();
						for (Map<String, Object> childMap : (List<Map<String, Object>>) data.get(swapDataVo.getVModel())) {
							Map<String, Object> childTableMap = new HashMap<>(childMap);
							Map<String, Object> childerrorMap = new HashMap<>(childMap);
							uniqueModel.setMain(false);
							StringJoiner childJoiner1 = new StringJoiner(",");
							boolean childHasError = this.checkExcelData(swapDataVo.getConfig().getChildren(), childMap, localCache, childTableMap, childJoiner1, childerrorMap, uniqueModel);
							if (childHasError) {
								childJoiner.add(childJoiner1.toString());
							} else {
								childTable.add(childTableMap);
							}
						}
						if (childJoiner.length() == 0) {
							insMap.put(swapDataVo.getVModel(), childTable);
						}else {
							errInfo.add(childJoiner.toString());
						}
						break;
					default:
						break;

				}
				/**
				 * 数据接口
				 */
				if (dataType != null) {
					List<Map<String, Object>> options = new ArrayList<>();
					String dataLabel = swapDataVo.getProps() != null ? swapDataVo.getProps().getProps().getLabel() : swapDataVo.getConfig().getProps().getLabel();
					String dataValue = swapDataVo.getProps() != null ? swapDataVo.getProps().getProps().getValue() : swapDataVo.getConfig().getProps().getValue();
					String children = swapDataVo.getProps() != null ? Optional.ofNullable(swapDataVo.getProps().getProps().getChildren()).orElse("") : "";

					boolean isCascader = ScipKeyConsts.CASCADER.equals(scipKey);

					String localCacheKey;
					Map<String, Object> dataInterfaceMap = new HashMap<>();
					//静态数据
					if (dataType.equals(OnlineDataTypeEnum.STATIC.getType())) {
						localCacheKey = String.format("%s-%s", swapDataVo.getVModel(), OnlineDataTypeEnum.STATIC.getType());
						if (!localCache.containsKey(localCacheKey)) {
							if (swapDataVo.getOptions() != null) {
								options = JsonUtil.getJsonToListMap(swapDataVo.getOptions());
								String Children = swapDataVo.getProps().getProps().getChildren();
								JSONArray staticData = JsonUtil.getListToJsonArray(options);
								getOptions(dataLabel, dataValue, Children, staticData, options);
							} else {
								options = JsonUtil.getJsonToListMap(swapDataVo.getSlot().getOptions());
							}
							Map<String, Object> finalDataInterfaceMap = new HashMap<>(16);
							String finalDataLabel = dataLabel;
							String finalDataValue = dataValue;
							options.stream().forEach(o -> {
								finalDataInterfaceMap.put(String.valueOf(o.get(finalDataLabel)), o.get(finalDataValue));
							});
							localCache.put(localCacheKey, finalDataInterfaceMap);
							dataInterfaceMap = finalDataInterfaceMap;
						} else {
							dataInterfaceMap = (Map<String, Object>) localCache.get(localCacheKey);
						}

						checkFormDataInteface(multiple,insMap,swapDataVo.getVModel(),label,dataInterfaceMap,valueList,errInfo,isCascader);
						//远端数据
					} else if (dataType.equals(OnlineDataTypeEnum.DYNAMIC.getType())) {
						localCacheKey = String.format("%s-%s-%s-%s", OnlineDataTypeEnum.DYNAMIC.getType(), swapDataVo.getConfig().getPropsUrl(), dataValue, dataLabel);
						if (!localCache.containsKey(localCacheKey)) {
							ActionResult actionResult = dataInterFaceApi.getDataInterfaceInfo(swapDataVo.getConfig().getPropsUrl());
							if (actionResult != null && actionResult.getData() != null) {
								List<Map<String, Object>> dycDataList = new ArrayList<>();
								if (actionResult.getData() instanceof List) {
									dycDataList = (List<Map<String, Object>>) actionResult.getData();
								}
								JSONArray dataAll = JsonUtil.getListToJsonArray(dycDataList);
								treeToList(dataLabel, dataValue, children, dataAll, options);
								Map<String, Object> finalDataInterfaceMap1 = new HashMap<>(16);
								String finalDataLabel2 = dataLabel;
								String finalDataValue1 = dataValue;
								options.stream().forEach(o -> {
									finalDataInterfaceMap1.put(String.valueOf(o.get(finalDataLabel2)), String.valueOf(o.get(finalDataValue1)));
								});
								dataInterfaceMap = finalDataInterfaceMap1;
								localCache.put(localCacheKey, dataInterfaceMap);
							}
						} else {
							dataInterfaceMap = (Map<String, Object>) localCache.get(localCacheKey);
						}
						checkFormDataInteface(multiple,insMap,swapDataVo.getVModel(),label,dataInterfaceMap,valueList,errInfo,isCascader);
						//数据字典
					} else if (dataType.equals(OnlineDataTypeEnum.DICTIONARY.getType())) {
						localCacheKey = String.format("%s-%s", OnlineDataTypeEnum.DICTIONARY.getType(), swapDataVo.getConfig().getDictionaryType());
						dataLabel = swapDataVo.getConfig().getProps().getLabel();
						dataValue = swapDataVo.getConfig().getProps().getValue();
						if (!localCache.containsKey(localCacheKey)) {
							List<DictionaryDataEntity> list = dictionaryDataApi.getDicList(swapDataVo.getConfig().getDictionaryType());
							options = list.stream().map(dic -> {
								Map<String, Object> dictionaryMap = new HashMap<>(16);
								dictionaryMap.put("id", dic.getId());
								dictionaryMap.put("enCode", dic.getEnCode());
								dictionaryMap.put("fullName", dic.getFullName());
								return dictionaryMap;
							}).collect(Collectors.toList());
							localCache.put(localCacheKey, options);
						} else {
							options = (List<Map<String, Object>>) localCache.get(localCacheKey);
						}
						Map<String, Object> finalDataInterfaceMap1 = new HashMap<>(16);
						String finalDataLabel3 = dataLabel;
						String finalDataValue3 = dataValue;
						options.stream().forEach(o -> finalDataInterfaceMap1.put(String.valueOf(o.get(finalDataLabel3)),o.get(finalDataValue3)));

						checkFormDataInteface(multiple,insMap,swapDataVo.getVModel(),label,finalDataInterfaceMap1,valueList,errInfo,isCascader);
					}
				}
			} catch (Exception e) {
				e.printStackTrace();
				errInfo.add(e.getMessage());
			}
		}
		if (errInfo.length() > 0) {
			errorMap.put("errorsInfo", errInfo.toString());
			insMap = errorMap;
			return true;
		} else {
			return false;
		}
	}

	private List<String> checkOptionsControl(boolean multiple, Map<String, Object> insMap, String vModel, String label, Map<String, Object> cacheMap, List<String> valueList, StringJoiner errInfo) {
		boolean error = false;
		if (!multiple) {
			//非多选填入多选值
			if (valueList.size() > 1) {
				error = true;
				errInfo.add(label + "非多选");
			}
		}
		List<String> dataList = new ArrayList<>();
		if (!error) {
			boolean errorHapen = false;
			for (String va : valueList) {
				Object vo = cacheMap.get(va);
				if (vo == null) {
					errorHapen = true;
				} else {
					dataList.add(vo.toString());
				}

			}
			if (errorHapen) {
				errInfo.add(label + "值不正确");
			} else {
				insMap.put(vModel, !multiple ? dataList.get(0) : JsonUtil.getObjectToString(dataList));
			}
		}
		return dataList;
	}

	public void checkCustomControl(OnlineCusCheckModel cusCheckModel, StringJoiner errInfo, String label){
		List<String> ableDepIds = cusCheckModel.getAbleDepIds();
		List<String> ableGroupIds = cusCheckModel.getAbleGroupIds();
		List<String> ablePosIds = cusCheckModel.getAblePosIds();
		List<String> ableRoleIds = cusCheckModel.getAbleRoleIds();
		List<String> ableUserIds = cusCheckModel.getAbleUserIds();
		List<String> dataList = cusCheckModel.getDataList();
		String controlType = cusCheckModel.getControlType();
		boolean contains;
		switch (controlType) {
			case ScipKeyConsts.DEPSELECT:
				if (ableDepIds.size() > 0) {
					for (String id : dataList){
						contains = ableDepIds.contains(id);
						if (!contains){
							errInfo.add(label + "值超出自定义范围");
							break;
						}
					}
				}
				break;
			case ScipKeyConsts.USERSELECT:
				List<String> objIds = new ArrayList<>();
				if (ableDepIds.size()>0){
					objIds.addAll(ableDepIds);
				}
				if (ableGroupIds.size()>0){
					objIds.addAll(ableGroupIds);
				}
				if (ablePosIds.size()>0){
					objIds.addAll(ablePosIds);
				}
				if (ableRoleIds.size()>0){
					objIds.addAll(ableRoleIds);
				}
				List<String> UserIds = userRelationApi.getListByObjectIdAll(objIds).stream().map(UserRelationEntity::getUserId).collect(Collectors.toList());
				UserIds.addAll(ableUserIds);
				for (String id : dataList){
					contains = UserIds.contains(id);
					if (!contains){
						errInfo.add(label + "值超出自定义范围");
						break;
					}
				}
				break;
			case ScipKeyConsts.POSSELECT:
				List<String> posIds = new ArrayList<>();
				if (ableDepIds.size()>0){
					List<String> depIds = organizeRelationApi.getRelationListByOrganizeId(ableDepIds,PermissionConst.POSITION).stream().map(OrganizeRelationEntity::getObjectId).collect(Collectors.toList());
					posIds.addAll(depIds);
				}
				if (ablePosIds.size()>0){
					posIds.addAll(ablePosIds);
				}
				for (String id : dataList){
					contains = posIds.contains(id);
					if (!contains){
						errInfo.add(label + "值超出自定义范围");
						break;
					}
				}
				break;
			default:
				break;
		}
	}

	public void checkFormDataInteface(boolean multiple, Map<String, Object> insMap, String vModel, String label,
																		Map<String, Object> cacheMap, List<String> valueList, StringJoiner errInfo, boolean isCascader) {
		List<String[]> staticStrData = new ArrayList<>();
		List<String> staticStrDataList1 = new ArrayList<>();
		List<String> staticStrDataList2 = new ArrayList<>();
		boolean hasError = false;
		boolean takeOne = false;
		for (String dicValue : valueList) {
			if (dicValue.contains("/") && isCascader){
				String[] split = dicValue.split("/");
				for (String s : split) {
					Object s1 = cacheMap.get(s);
					if (s1 != null) {
						staticStrDataList2.add(s1.toString());
						staticStrDataList1.add(s1.toString());
					} else {
						hasError = true;
					}
				}
				staticStrData.add(staticStrDataList2.toArray(new String[staticStrDataList2.size()]));
			}else {
				takeOne =true;
				Object s1 = cacheMap.get(dicValue);
				if (s1 != null) {
					staticStrDataList1.add(s1.toString());
				} else {
					hasError = true;
				}
			}
		}

		if (hasError){
			errInfo.add(label + "值不正确");
		}else {
			String v = multiple ?  takeOne ? JsonUtil.getObjectToString(staticStrDataList1) : JsonUtil.getObjectToString(staticStrData)
					: takeOne ? staticStrDataList1.get(0) : JsonUtil.getObjectToString(staticStrDataList1);
			insMap.put(vModel, v);
		}
	}

	private void setCurrentNodeName(List<String> ids, Map<String, String> nodeNameMap) {
		if(ids.size() > 0) {
			List<FlowTaskCurrentNode> currentNodeNames = flowTaskApi.getCurrentNodeName(ids);
			for(FlowTaskCurrentNode node : currentNodeNames) {
				nodeNameMap.put(node.getFlowTaskId(), node.getCurrentNodeName());
			}
		}
	}

}
