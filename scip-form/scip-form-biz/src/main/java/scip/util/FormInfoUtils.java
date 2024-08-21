package scip.util;

import cn.hutool.core.date.TemporalAccessorUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONValidator;
import scip.model.form.MultipleControlEnum;
import scip.permission.OrganizeApi;
import scip.permission.PositionApi;
import scip.permission.UserApi;
import scip.permission.model.user.UserInfoVO;
import scip.util.visiual.ScipKeyConsts;
import scip.model.visualJson.FieLdsModel;
import scip.permission.entity.OrganizeEntity;
import scip.permission.entity.PositionEntity;
import scip.permission.entity.UserEntity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import springfox.documentation.spring.web.json.Json;

import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAccessor;
import java.util.*;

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
public class FormInfoUtils {
	@Autowired
	private UserApi userService;
	@Autowired
	private PositionApi positionService;
	@Autowired
	private OrganizeApi organizeService;


	/**
	 * 转换数据格式(编辑页)
	 *
	 * @param modelList 控件
	 * @param dataMap 数据
	 * @return
	 */
	public Map<String, Object> swapDataInfoType(List<FieLdsModel> modelList, Map<String, Object> dataMap) {
		dataMap = Optional.ofNullable(dataMap).orElse(new HashMap<>());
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
					try {
						List<Map<String, Object>> fileList = JsonUtil.getJsonToListMap(String.valueOf(value));
						dataMap.put(vModel, fileList);
					} catch (Exception e) {
						dataMap.remove(vModel);
					      log.error(e.getMessage());
					}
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

				case ScipKeyConsts.SWITCH:
				case ScipKeyConsts.SLIDER:
					dataMap.put(vModel, value != null ? Integer.parseInt(String.valueOf(value)) : null);
					break;
				//系统自动生成控件
				case ScipKeyConsts.CURRORGANIZE:
				case ScipKeyConsts.CURRDEPT:
					if ("all".equals(swapDataVo.getShowLevel())){
						//todo
						String organizeName="";
//						String organizeName = PermissionUtil.getLinkInfoByOrgId(String.valueOf(value), organizeService, false);
						dataMap.put(vModel,organizeName);
					}else {
						OrganizeEntity organizeEntity = organizeService.getInfoById(String.valueOf(value));
						dataMap.put(vModel, Objects.nonNull(organizeEntity) ? organizeEntity.getFullName() : value);
					}
					break;

				case ScipKeyConsts.CURRPOSITION:
					PositionEntity positionEntity = positionService.queryInfoById(String.valueOf(value));
					dataMap.put(vModel, Objects.nonNull(positionEntity) ? positionEntity.getFullName() : value);
					break;

				case ScipKeyConsts.CREATEUSER:
				case ScipKeyConsts.MODIFYUSER:
					UserInfoVO userEntity = userService.getInfo(String.valueOf(value)).getData();
					String userValue = Objects.nonNull(userEntity) ? userEntity.getAccount().equalsIgnoreCase("admin")
							? "管理员/admin" :  userEntity.getRealName() + "/" + userEntity.getAccount(): String.valueOf(value);
					dataMap.put(vModel, userValue);
					break;

				case ScipKeyConsts.CREATETIME:
				case ScipKeyConsts.MODIFYTIME:
					dataMap.put(vModel, value);
					String pattern = "yyyy-MM-dd HH:mm:ss";
					if(ObjectUtil.isNotEmpty(value)){

						if(value instanceof java.sql.Timestamp) {
							dataMap.put(vModel, DateUtil.dateToString(DateUtil.localDateTimeToDate(((Timestamp) value).toLocalDateTime()), pattern));
						} else {
							dataMap.put(vModel, DateUtil.dateToString(DateUtil.localDateTimeToDate((LocalDateTime) value), pattern));
						}
					}
					break;
				default:
					if (FormPublicUtils.getMultiple(String.valueOf(value), MultipleControlEnum.MULTIPLE_JSON_TWO.getMultipleChar())) {
						String[][] data = JsonUtil.getJsonToBean(String.valueOf(value), String[][].class);
						dataMap.put(vModel, data);
					} else if (FormPublicUtils.getMultiple(String.valueOf(value), MultipleControlEnum.MULTIPLE_JSON_ONE.getMultipleChar())) {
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
	 * 转换数据格式(编辑页)
	 *
	 * @param modelList 控件
	 * @param dataMap 数据
	 * @return
	 */
	public Map<String, Object> getInitLineData(List<FieLdsModel> modelList, Map<String, Object> dataMap) {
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
						//todo PermissionUtil
						String organizeName="";
//						String organizeName = PermissionUtil.getLinkInfoByOrgId(String.valueOf(value), organizeService, false);
						dataMap.put(vModel,organizeName);
					}else {
						OrganizeEntity organizeEntity = organizeService.getInfoById(String.valueOf(value));
						dataMap.put(vModel, Objects.nonNull(organizeEntity) ? organizeEntity.getFullName() : value);
					}
					break;

				case ScipKeyConsts.CURRPOSITION:
					PositionEntity positionEntity = positionService.queryInfoById(String.valueOf(value));
					dataMap.put(vModel, Objects.nonNull(positionEntity) ? positionEntity.getFullName() : value);
					break;

				case ScipKeyConsts.CREATEUSER:
				case ScipKeyConsts.MODIFYUSER:
					UserInfoVO userEntity = userService.getInfo(String.valueOf(value)).getData();
					String userValue = Objects.nonNull(userEntity) ? userEntity.getAccount().equalsIgnoreCase("admin")
							? "管理员" :  userEntity.getRealName() : String.valueOf(value);
					dataMap.put(vModel, userValue);
					break;
				default:
					if (FormPublicUtils.getMultiple(String.valueOf(value), MultipleControlEnum.MULTIPLE_JSON_TWO.getMultipleChar())) {
						String[][] data = JsonUtil.getJsonToBean(String.valueOf(value), String[][].class);
						dataMap.put(vModel, data);
					} else if (FormPublicUtils.getMultiple(String.valueOf(value), MultipleControlEnum.MULTIPLE_JSON_ONE.getMultipleChar())) {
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


}
