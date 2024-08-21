package scip.onlinedev.util.onlineDevUtil;

import cn.hutool.core.date.TemporalAccessorUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import scip.base.ActionResult;
import scip.base.AreaApi;
import scip.base.DataInterFaceApi;
import scip.base.DictionaryDataApi;
import scip.base.entity.DictionaryDataEntity;
import scip.base.entity.VisualdevEntity;
import scip.base.service.*;
import scip.model.visualJson.analysis.FormModel;
import scip.onlinedev.model.OnlineDevData;
import scip.onlinedev.model.OnlineDevEnum.MultipleControlEnum;
import scip.onlinedev.model.OnlineDevEnum.OnlineDataTypeEnum;
import scip.onlinedev.model.VisualdevModelDataInfoVO;
import scip.model.visualJson.FieLdsModel;
import scip.model.visualJson.props.PropsBeanModel;
import scip.onlinedev.service.VisualDevInfoService;
import scip.onlinedev.service.VisualdevModelDataService;
import scip.permission.OrganizeApi;
import scip.permission.PositionApi;
import scip.permission.UserApi;
import scip.permission.entity.*;
import scip.util.DateUtil;
import scip.util.JsonUtil;
import scip.util.RedisUtil;
import scip.util.StringUtil;
import scip.util.visiual.ScipKeyConsts;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAccessor;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static scip.util.FlowFormCustomUtils.exchangeClob;

/**
 * 在线详情编辑工具类
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Slf4j
@Component
public class OnlineDevInfoUtils {
	@Autowired
	private  RedisUtil redisUtil;
	@Autowired
	private DictionaryDataApi dictionaryDataApi;
	@Autowired
	private UserApi userApi;
	@Autowired
	private PositionApi positionApi;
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
	private AreaApi areaApi;

	private Map<String, String> nullDatamap = new HashMap<>();

	/**
	 * 数据转换(不取缓存)
	 *
	 * @param modelList
	 * @param dataMap
	 * @return
	 */
	public Map<String, Object> swapChildTableDataInfo(List<FieLdsModel> modelList, Map<String, Object> dataMap, List<FormModel> codeList) {
		Map<String, Object> dataCopyMap = new HashMap<>();
		dataCopyMap.putAll(dataMap);

		Map<String, Map<String, Object>> dataDetailMap = new HashMap<>();
		try {
			for (FieLdsModel swapDataVo : modelList) {
				String scipKey = swapDataVo.getConfig().getScipKey();
				String dataType = swapDataVo.getConfig().getDataType();
				String vModel = swapDataVo.getVModel();
				Object val = dataMap.get(vModel);
				String modelValue = String.valueOf(val);
				if (StringUtil.isEmpty(modelValue) || "null".equals(modelValue)) {
					continue;
				}
				if (dataType != null) {
					//数据接口的数据存放
					String label;
					String value;
					String Children = "";
					List<Map<String, Object>> options = new ArrayList<>();
					if (swapDataVo.getConfig().getScipKey().equals(ScipKeyConsts.CASCADER) || swapDataVo.getConfig().getScipKey().equals(ScipKeyConsts.TREESELECT)) {
						PropsBeanModel propsBeanModel = JsonUtil.getJsonToBean(swapDataVo.getProps().getProps(), PropsBeanModel.class);
						label = propsBeanModel.getLabel();
						value = propsBeanModel.getValue();
						Children = propsBeanModel.getChildren();
					} else {
						label = swapDataVo.getConfig().getProps().getLabel();
						value = swapDataVo.getConfig().getProps().getValue();
					}
					if (dataType.equals(OnlineDataTypeEnum.STATIC.getType())) {
						if (StringUtil.isNotEmpty(swapDataVo.getOptions())) {
							options = JsonUtil.getJsonToListMap(swapDataVo.getOptions());
							if (ObjectUtil.isNotEmpty(swapDataVo.getProps().getPropsModel())) {
								Children = swapDataVo.getProps().getPropsModel().getChildren();
							} else {
								PropsBeanModel propsBeanModel = JsonUtil.getJsonToBean(swapDataVo.getProps().getProps(), PropsBeanModel.class);
								Children = propsBeanModel.getChildren();
							}
							JSONArray data = JsonUtil.getListToJsonArray(options);
							OnlineDevListUtils.getOptions(label, value, Children, data, options);
						} else {
							options = JsonUtil.getJsonToListMap(swapDataVo.getSlot().getOptions());
						}
					}
					if (dataType.equals(OnlineDataTypeEnum.DYNAMIC.getType())) {
						ActionResult data = dataInterFaceApi.getDataInterfaceInfo(swapDataVo.getInterfaceId(),nullDatamap);
						//api调用 序列化为linkedHashMap
						LinkedHashMap<String,List<Map<String, Object>>> actionVo = (LinkedHashMap<String,List<Map<String, Object>>>) data.getData();
						if (actionVo!=null){
							List<Map<String, Object>> dataList =  actionVo.get("data");
							JSONArray dataAll = JsonUtil.getListToJsonArray(dataList);
							treeToList(label, value, Children, dataAll, options);
						}
					}
					if (dataType.equals(OnlineDataTypeEnum.DICTIONARY.getType())) {
						List<DictionaryDataEntity> list = dictionaryDataApi.getDicList(swapDataVo.getConfig().getDictionaryType());
						options = list.stream().map(dic -> {
							Map<String, Object> dictionaryMap = new HashMap<>(16);
							dictionaryMap.put("id", dic.getId());
							dictionaryMap.put("enCode", dic.getEnCode());
							dictionaryMap.put("fullName", dic.getFullName());
							return dictionaryMap;
						}).collect(Collectors.toList());
					}

					Map<String, String> dataInterfaceMap = new HashMap<>(16);
					options.stream().forEach(o -> {
						dataInterfaceMap.put(String.valueOf(o.get(value)), String.valueOf(o.get(label)));
					});

					List<String> valueList = new ArrayList<>();
					if (OnlinePublicUtils.getMultiple(modelValue, MultipleControlEnum.MULTIPLE_JSON_TWO.getMultipleChar())) {
						String[][] data = JsonUtil.getJsonToBean(modelValue, String[][].class);
						for (String[] casData : data) {
							for (String s : casData) {
								valueList.add(s);
							}
						}
					} else if (OnlinePublicUtils.getMultiple(modelValue, MultipleControlEnum.MULTIPLE_JSON_ONE.getMultipleChar())) {
						valueList = JsonUtil.getJsonToList(modelValue, String.class);
					} else {
						valueList.add(modelValue);
					}
					String allValue = valueList.stream().map(va -> dataInterfaceMap.get(va)).collect(Collectors.joining(","));
					dataMap.put(vModel, allValue);
				} else {
					switch (scipKey) {
						//公司组件
						case ScipKeyConsts.COMSELECT:
							//部门组件
						case ScipKeyConsts.DEPSELECT:
							//所属部门
						case ScipKeyConsts.CURRDEPT:
							dataMap.put(vModel, getOrgValue(modelValue));
							break;

						//所属组织
						case ScipKeyConsts.CURRORGANIZE:
							boolean isAll = "all".equals(swapDataVo.getShowLevel());
								if (isAll){
										List<OrganizeEntity> organizeList = organizeApi.getOrganizeId(modelValue);
										Collections.reverse(organizeList);
										String value = organizeList.stream().map(OrganizeEntity::getFullName).collect(Collectors.joining("/"));
										dataMap.put(vModel,value);
								}else {
									OrganizeEntity organizeEntity = organizeApi.getInfoById(modelValue);
									dataMap.put(vModel, Objects.nonNull(organizeEntity) ? organizeEntity.getFullName() : modelValue);
								}
							break;

						//岗位组件
						case ScipKeyConsts.POSSELECT:
							//所属岗位
						case ScipKeyConsts.CURRPOSITION:
							dataMap.put(vModel,getPosValue(modelValue));
							break;

						//用户组件
						case ScipKeyConsts.USERSELECT:
							//创建用户
						case ScipKeyConsts.CREATEUSER:
							//修改用户
						case ScipKeyConsts.MODIFYUSER:
							if ("admin".equals(modelValue)){
								dataMap.put(vModel, "管理员");
							} else {
								dataMap.put(vModel,getUserValue(modelValue));
							}
							break;

						//省市区联动
						case ScipKeyConsts.ADDRESS:
							String value = String.valueOf(dataMap.get(vModel));
							if (OnlinePublicUtils.getMultiple(value, MultipleControlEnum.MULTIPLE_JSON_TWO.getMultipleChar())) {
								String[][] data = JsonUtil.getJsonToBean(value, String[][].class);
								List<String> addList = new ArrayList<>();
								for (String[] AddressData : data) {
									List<String> adList = new ArrayList<>();
									for (String s : AddressData) {
										adList.add(s);
									}
									addList.add(String.join("/", areaApi.getByIdList(adList).stream().map(pro->pro.getFullName()).collect(Collectors.toList())));
								}
								dataMap.put(vModel, String.join(";", addList));
							} else {
								List<String> proDataS = JsonUtil.getJsonToList(value, String.class);
								dataMap.put(vModel, String.join(",",	areaApi.getByIdList(proDataS).stream().map(pro->pro.getFullName()).collect(Collectors.toList())));
							}
							break;

						case ScipKeyConsts.RELATIONFORM:
							VisualdevEntity entity = visualdevService.getInfo(swapDataVo.getModelId());
							VisualdevModelDataInfoVO infoVO;
							String keyId = String.valueOf(dataMap.get(vModel));
							Map<String, Object> formDataMap = new HashMap<>(16);
							if (!StringUtil.isEmpty(entity.getVisualTables()) && !OnlineDevData.TABLE_CONST.equals(entity.getVisualTables())) {
								infoVO = visualDevInfoService.getDetailsDataInfo(keyId, entity);
							} else {
								infoVO = visualdevModelDataService.infoDataChange(keyId, entity);
							}
							formDataMap = JsonUtil.stringToMap(infoVO.getData());
							String relationField = swapDataVo.getRelationField();
							if (formDataMap!=null && formDataMap.size() > 0) {
								dataMap.put(vModel + "_id", dataMap.get(vModel));
								dataMap.put(vModel, formDataMap.get(relationField));
								dataDetailMap.put(vModel, formDataMap);
							}
							break;

						case ScipKeyConsts.POPUPSELECT:
							ActionResult data = dataInterFaceApi.getDataInterfaceInfo(swapDataVo.getInterfaceId(),nullDatamap);
							//api调用 序列化为linkedHashMap
							LinkedHashMap<String,List<Map<String, Object>>> actionVo = (LinkedHashMap<String,List<Map<String, Object>>>) data.getData();
							List<Map<String, Object>> mapList = actionVo.get("data")!=null ? actionVo.get("data"): new ArrayList<>();
							Map<String, Object> PopMap = mapList.stream().filter(map -> map.get(swapDataVo.getPropsValue()).equals(dataMap.get(vModel))).findFirst().orElse(null);
							if (PopMap.size()>0){
								dataMap.put(vModel + "_id", dataMap.get(vModel));
								dataMap.put(vModel, PopMap.get(swapDataVo.getColumnOptions().get(0).getValue()));
								dataDetailMap.put(vModel,PopMap);
							}
							break;
						case ScipKeyConsts.MODIFYTIME:
						case ScipKeyConsts.CREATETIME:
						case ScipKeyConsts.DATE:
							//判断是否为时间戳格式
							String format;
							String dateData = String.valueOf(dataMap.get(vModel));
							String dateSwapInfo = swapDataVo.getFormat() != null ? swapDataVo.getFormat() : swapDataVo.getType() != null && swapDataVo.getType().equals(ScipKeyConsts.DATE) ? "yyyy-MM-dd" : "yyyy-MM-dd HH:mm:ss";
							if (!dateData.contains("-") && !dateData.contains(":") && dateData.length() > 10) {
								DateTimeFormatter ftf = DateTimeFormatter.ofPattern(dateSwapInfo);
								format = ftf.format(LocalDateTime.ofInstant(Instant.ofEpochMilli((Long) dataMap.get(vModel)), ZoneId.of("+8")));
							} else {
								format = dateData;
							}
							if (format.contains(".")) {
								format = format.substring(0, format.lastIndexOf("."));
							}
							SimpleDateFormat sdf = new SimpleDateFormat(dateSwapInfo);
							try {
								Date date = sdf.parse(format);
								String outTime = sdf.format(sdf.parse(DateUtil.dateFormat(date)));
								dataMap.put(vModel, outTime);
							} catch (ParseException e) {
								e.printStackTrace();
							}
							break;

						//开关 滑块
						case ScipKeyConsts.SWITCH:
							String switchValue = String.valueOf(dataMap.get(vModel)).equals("1") ? swapDataVo.getActiveTxt() : swapDataVo.getInactiveTxt();
							dataMap.put(vModel, switchValue);
							break;

						case ScipKeyConsts.SLIDER:
							dataMap.put(vModel, dataMap.get(vModel) != null ? Integer.parseInt(String.valueOf(dataMap.get(vModel))) : null);
							break;

						case ScipKeyConsts.UPLOADFZ:
						case ScipKeyConsts.UPLOADIMG:
							try {
								List<Map<String, Object>> fileList = JsonUtil.getJsonToListMap(String.valueOf(dataMap.get(vModel)));
								dataMap.put(vModel, fileList);
							}
							catch (Exception e){
								log.error(e.getMessage());
							}
							break;

						default:
							break;
					}
				}
			}
			//转换二维码
			swapCodeDataInfo(codeList, dataMap, dataCopyMap);
			//关联选择属性
			if (dataDetailMap.size() > 0) {
				getDataAttr(modelList, dataMap, dataDetailMap);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return dataMap;
	}


	/**
	 * 转换数据格式(编辑页)
	 *
	 * @param modelList 控件
	 * @param dataMap 数据
	 * @return
	 */
	public Map<String, Object> swapDataInfoType(List<FieLdsModel> modelList, Map<String, Object> dataMap) throws SQLException, IOException {
		dataMap = Optional.ofNullable(dataMap).orElse(new HashMap<>());
		try {
			dataMap=  exchangeClob(dataMap);
			List<String> systemConditions = new ArrayList(){{
				add(ScipKeyConsts.CURRORGANIZE);
				add(ScipKeyConsts.CURRDEPT);
				add(ScipKeyConsts.CURRPOSITION);
			}};
		for (FieLdsModel swapDataVo : modelList) {
			String scipKey = swapDataVo.getConfig().getScipKey();
			String vModel = swapDataVo.getVModel();
			Object value = dataMap.get(vModel);
			if (value == null || ObjectUtil.isEmpty(value)) {
					if (systemConditions.contains(scipKey)){
						dataMap.put(vModel, " ");
					}
				continue;
			}
			switch (scipKey) {
				case ScipKeyConsts.UPLOADFZ:
				case ScipKeyConsts.UPLOADIMG:
					List<Map<String, Object>> fileList = JsonUtil.getJsonToListMap(String.valueOf(value));
					dataMap.put(vModel, fileList);
					break;

					case ScipKeyConsts.DATE:
						//处理为时间戳
						String dateSwapInfo = swapDataVo.getFormat() != null ? swapDataVo.getFormat() : swapDataVo.getType() != null && swapDataVo.getType().equals(ScipKeyConsts.DATE) ? "yyyy-MM-dd" : "yyyy-MM-dd HH:mm:ss";
						SimpleDateFormat sdf = new SimpleDateFormat(dateSwapInfo);
						String s1 = String.valueOf(value);
						Long s = null;
						try {
							if(value instanceof TemporalAccessor){
								s1 = TemporalAccessorUtil.format((TemporalAccessor) value, dateSwapInfo);
							}
							s = sdf.parse(s1).getTime();
						} catch (ParseException e) {
							e.printStackTrace();
						}
						dataMap.put(vModel, s);
						break;
					case ScipKeyConsts.CREATETIME:
					case ScipKeyConsts.MODIFYTIME:
						dataMap.put(vModel, value);
						String pattern = "yyyy-MM-dd HH:mm:ss";
						if(ObjectUtil.isNotEmpty(value)){
							if(value instanceof LocalDateTime) {
								dataMap.put(vModel, DateUtil.dateToString(DateUtil.localDateTimeToDate((LocalDateTime) value), pattern));
							}else if(value instanceof Timestamp){
								dataMap.put(vModel, DateUtil.dateToString(DateUtil.TimeStampToDate((Timestamp) value), pattern));
							}
						}
						break;
					case ScipKeyConsts.SWITCH:
					case ScipKeyConsts.SLIDER:
						dataMap.put(vModel, value != null ? Integer.parseInt(String.valueOf(value)) : null);
						break;
				case ScipKeyConsts.CURRPOSITION:
					PositionEntity positionEntity = positionApi.queryInfoById(String.valueOf(value));
					dataMap.put(vModel, Objects.nonNull(positionEntity) ? positionEntity.getFullName() : value);
					break;

				case ScipKeyConsts.CREATEUSER:
				case ScipKeyConsts.MODIFYUSER:
					UserEntity userEntity = userApi.getInfoById(String.valueOf(value));
						String userValue = Objects.nonNull(userEntity) ? userEntity.getAccount().equalsIgnoreCase("admin")
								? "管理员" :  userEntity.getRealName() : String.valueOf(value);
					dataMap.put(vModel, userValue);
					break;
				case ScipKeyConsts.CURRORGANIZE:
					OrganizeEntity infoById = organizeApi.getInfoById(String.valueOf(value));
					dataMap.put(vModel, infoById.getFullName());
					break;
				default:
					if (OnlinePublicUtils.getMultiple(String.valueOf(value), MultipleControlEnum.MULTIPLE_JSON_TWO.getMultipleChar())) {
						String[][] data = JsonUtil.getJsonToBean(String.valueOf(value), String[][].class);
						dataMap.put(vModel, data);
					} else if (OnlinePublicUtils.getMultiple(String.valueOf(value), MultipleControlEnum.MULTIPLE_JSON_ONE.getMultipleChar())) {
						List<String> list = JsonUtil.getJsonToList(String.valueOf(value), String.class);
						dataMap.put(vModel, list);
					} else {
						dataMap.put(vModel, value);
					}
					break;
			}
		}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return dataMap;
	}


	/**
	 * 转换数据格式(编辑页)
	 *
	 * @param modelList 控件
	 * @param dataMap 数据
	 * @return
	 */
	public  Map<String, Object> getInitLineData(List<FieLdsModel> modelList, Map<String, Object> dataMap) {
		for (FieLdsModel swapDataVo : modelList) {
			String scipKey = swapDataVo.getConfig().getScipKey();
			String vModel = swapDataVo.getVModel();
			Object value = dataMap.get(vModel);
			if (value == null || ObjectUtil.isEmpty(value)) {
				continue;
			}
			switch (scipKey) {
				case ScipKeyConsts.UPLOADFZ:
				case ScipKeyConsts.UPLOADIMG:
					List<Map<String, Object>> fileList = JsonUtil.getJsonToListMap(String.valueOf(value));
					dataMap.put(vModel, fileList);
					break;

				case ScipKeyConsts.DATE:
					//处理为时间戳
					String dateSwapInfo = swapDataVo.getFormat() != null ? swapDataVo.getFormat() : swapDataVo.getType() != null && swapDataVo.getType().equals(ScipKeyConsts.DATE) ? "yyyy-MM-dd" : "yyyy-MM-dd HH:mm:ss";
					SimpleDateFormat sdf = new SimpleDateFormat(dateSwapInfo);
					String s1 = String.valueOf(value);
					Long s = null;
					try {
						s = sdf.parse(s1).getTime();
					} catch (ParseException e) {
						e.printStackTrace();
					}
					dataMap.put(vModel, s);
					break;

				case ScipKeyConsts.SWITCH:
				case ScipKeyConsts.SLIDER:
					dataMap.put(vModel, value != null ? Integer.parseInt(String.valueOf(value)) : null);
					break;
				//系统自动生成控件
				case ScipKeyConsts.CURRORGANIZE:
				case ScipKeyConsts.CURRDEPT:
					if ("all".equals(swapDataVo.getShowLevel())){
						List<OrganizeEntity> organizeList = organizeApi.getOrganizeId(String.valueOf(value));
						Collections.reverse(organizeList);
						String organizeName = organizeList.stream().map(OrganizeEntity::getFullName).collect(Collectors.joining("/"));
						dataMap.put(vModel,organizeName);
					}else {
						OrganizeEntity organizeEntity = organizeApi.getInfoById(String.valueOf(value));
						dataMap.put(vModel, Objects.nonNull(organizeEntity) ? organizeEntity.getFullName() : value);
					}
					break;

				case ScipKeyConsts.CURRPOSITION:
					PositionEntity positionEntity = positionApi.queryInfoById(String.valueOf(value));
					dataMap.put(vModel, Objects.nonNull(positionEntity) ? positionEntity.getFullName() : value);
					break;

				case ScipKeyConsts.CREATEUSER:
				case ScipKeyConsts.MODIFYUSER:
					UserEntity userEntity = userApi.getInfoById(String.valueOf(value));
					String userValue = Objects.nonNull(userEntity) ? userEntity.getAccount().equalsIgnoreCase("admin")
							? "管理员" :  userEntity.getRealName() : String.valueOf(value);
					dataMap.put(vModel, userValue);
					break;
				default:
					if (OnlinePublicUtils.getMultiple(String.valueOf(value), MultipleControlEnum.MULTIPLE_JSON_TWO.getMultipleChar())) {
						String[][] data = JsonUtil.getJsonToBean(String.valueOf(value), String[][].class);
						dataMap.put(vModel, data);
					} else if (OnlinePublicUtils.getMultiple(String.valueOf(value), MultipleControlEnum.MULTIPLE_JSON_ONE.getMultipleChar())) {
						List<String> list = JsonUtil.getJsonToList(String.valueOf(value), String.class);
						dataMap.put(vModel, list);
					} else {
						dataMap.put(vModel, value);
					}
					break;
			}
		}
		return dataMap;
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
	 * 生成关联属性（弹窗选择属性,关联表单属性）
	 * @param fieLdsModelList
	 * @param dataMap
	 * @param dataDetailMap
	 */
	private static void getDataAttr(List<FieLdsModel> fieLdsModelList, Map<String, Object> dataMap, Map<String, Map<String, Object>> dataDetailMap) {
		for (FieLdsModel fieLdsModel : fieLdsModelList) {
			String scipKey = fieLdsModel.getConfig().getScipKey();
			if (scipKey.equals(ScipKeyConsts.RELATIONFORM_ATTR) || scipKey.equals(ScipKeyConsts.POPUPSELECT_ATTR)) {
				String relationField = fieLdsModel.getRelationField();
				String showField = fieLdsModel.getShowField();
				Map<String, Object> formDataMap = dataDetailMap.get(relationField);
				dataMap.put(relationField + "_" + showField, formDataMap.get(showField));
			}
		}
	}

	/**
	 * 转换组织
	 * @param modelValue
	 * @return
	 */
	private  String getOrgValue(String modelValue) {
		String orgValue;
		List<String> valueList;
		if (OnlinePublicUtils.getMultiple(modelValue, MultipleControlEnum.MULTIPLE_JSON_TWO.getMultipleChar())) {
			String[][] prgArray = JsonUtil.getJsonToBean(modelValue, String[][].class);
			List<String> addList = new ArrayList<>();
			for (String[] prgData : prgArray) {
				List<String> adList = new ArrayList<>();
				for (String s : prgData) {
					OrganizeEntity info = organizeApi.getInfoById(s);
					adList.add(Objects.nonNull(info) ? info.getFullName() : "");
				}
				String porData = adList.stream().collect(Collectors.joining("/"));
				addList.add(porData);
			}
			orgValue = String.join(";", addList);
		} else {
			if (OnlinePublicUtils.getMultiple(modelValue, MultipleControlEnum.MULTIPLE_JSON_ONE.getMultipleChar())) {
				valueList = JsonUtil.getJsonToList(modelValue, String.class);
			} else {
				valueList = Stream.of(modelValue.split(",")).collect(Collectors.toList());
			}
			String allValue = valueList.stream().map(va -> {
				OrganizeEntity organizeEntity = organizeApi.getInfoById(va);
				return Objects.nonNull(organizeEntity) ? organizeEntity.getFullName() : va;
			}).collect(Collectors.joining(","));
			orgValue = allValue;
		}
		return orgValue;
	}

	/**
	 * 转换岗位
	 * @param modelValue
	 * @return
	 */
	private String getPosValue(String modelValue){
		String posValue;
		List<String> valueList;
		if (OnlinePublicUtils.getMultiple(modelValue, MultipleControlEnum.MULTIPLE_JSON_TWO.getMultipleChar())) {
			String[][] prgArray = JsonUtil.getJsonToBean(modelValue, String[][].class);
			List<String> addList = new ArrayList<>();
			for (String[] prgData : prgArray) {
				List<String> adList = new ArrayList<>();
				for (String s : prgData) {
					PositionEntity info = positionApi.queryInfoById(s);
					adList.add(Objects.nonNull(info) ? info.getFullName() : "");
				}
				String porData = adList.stream().collect(Collectors.joining("/"));
				addList.add(porData);
			}
			posValue = String.join(";", addList);
		} else {
			if (OnlinePublicUtils.getMultiple(modelValue, MultipleControlEnum.MULTIPLE_JSON_ONE.getMultipleChar())) {
				valueList = JsonUtil.getJsonToList(modelValue, String.class);
			} else {
				valueList = Stream.of(modelValue.split(",")).collect(Collectors.toList());
			}
			String allValue = valueList.stream().map(va -> {
				PositionEntity positionEntity = positionApi.queryInfoById(va);
				return Objects.nonNull(positionEntity) ? positionEntity.getFullName() : va;
			}).collect(Collectors.joining(","));
			posValue = allValue;
		}
		return posValue;
	}

	/**
	 * 转换用户
	 * @param modelValue
	 * @return
	 */
	private  String getUserValue(String modelValue){
		String userValue;
		List<String> valueList;
		if (OnlinePublicUtils.getMultiple(modelValue, MultipleControlEnum.MULTIPLE_JSON_TWO.getMultipleChar())) {
			String[][] prgArray = JsonUtil.getJsonToBean(modelValue, String[][].class);
			List<String> addList = new ArrayList<>();
			for (String[] prgData : prgArray) {
				List<String> adList = new ArrayList<>();
				for (String s : prgData) {
					UserEntity info = userApi.getInfoById(s);
					adList.add(Objects.nonNull(info) ? info.getRealName()+ "/" + info.getAccount() : "");
				}
				String porData = adList.stream().collect(Collectors.joining("/"));
				addList.add(porData);
			}
			userValue = String.join(";", addList);
		} else {
			if (OnlinePublicUtils.getMultiple(modelValue, MultipleControlEnum.MULTIPLE_JSON_ONE.getMultipleChar())) {
				valueList = JsonUtil.getJsonToList(modelValue, String.class);
			} else {
				valueList = Stream.of(modelValue.split(",")).collect(Collectors.toList());
			}
			String allValue = valueList.stream().map(va -> {
				UserEntity userEntity = userApi.getInfoById(va);
				return Objects.nonNull(userEntity) ? userEntity.getRealName() + "/" + userEntity.getAccount() : va;
			}).collect(Collectors.joining(","));
			userValue = allValue;
		}
		return userValue;
	}


}
