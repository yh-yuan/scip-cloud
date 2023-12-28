package scip.onlinedev.util.onlineDevUtil;


import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONArray;
import scip.database.model.dbfield.JdbcColumnModel;
import scip.database.model.dto.PrepSqlDTO;
import scip.database.model.entity.DbLinkEntity;
import scip.database.util.JdbcUtil;
import scip.onlinedev.model.OnlineDevListModel.OnlineColumnFieldModel;
import scip.onlinedev.model.OnlineDevListModel.OnlineDevListDataVO;
import scip.onlinedev.model.OnlineDevListModel.VisualColumnSearchVO;
import scip.util.StringUtil;
import scip.util.visiual.ScipKeyConsts;

import java.util.*;
import java.util.stream.Collectors;

/**
 *
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
public class OnlineDatabaseUtils {
	public static List<OnlineDevListDataVO> getTableDataList(DbLinkEntity dbLinkEntity, String sql, String pKeyName, List<OnlineColumnFieldModel> childFieldList)  {
		List<OnlineDevListDataVO> list = new ArrayList<>();
		try {
			List<List<JdbcColumnModel>> fieldMods = JdbcUtil.queryJdbcColumns(new PrepSqlDTO(sql).withConn(dbLinkEntity)).setIsValue(true).get();
			List<Map<String,Object>> dataList = new ArrayList<>();

			for (List<JdbcColumnModel> dblist : fieldMods){
				Map<String,Object> dataMap =new HashMap<>();
				HashMap<String, Object> collect = dblist.stream().collect(Collectors.toMap(s -> Optional.ofNullable(s.getField()).orElse(""), s -> Optional.ofNullable(s.getValue()).orElse(""), (a, b) -> b, HashMap::new));
				dataMap.putAll(collect);
				for (OnlineColumnFieldModel on : childFieldList){
					//需要替换的子表字段
					JdbcColumnModel fieldMod = dblist.stream()
							.filter(dbMod -> dbMod.getTable().equalsIgnoreCase(on.getTableName())
									&& dbMod.getField().equalsIgnoreCase(on.getField())).findFirst().orElse(null);
					//将数据转成map格式
					if (ObjectUtil.isNotEmpty(fieldMod)){
						dataMap.remove(fieldMod.getField());
						dataMap.put(on.getOriginallyField(),fieldMod.getValue());
					}
				}
				dataList.add(dataMap);
			}

			for (Map<String, Object> dataMap : dataList) {
				OnlineDevListDataVO dataVo = new OnlineDevListDataVO();
				dataMap = toLowerKey(dataMap);
				dataVo.setData(dataMap);
				if (dataMap.containsKey(pKeyName.toUpperCase())) {
					dataVo.setId(String.valueOf(dataMap.get(pKeyName.toUpperCase())));
				}
				list.add(dataVo);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return list;
	}

	public static Map<String, Object> toLowerKey(Map<String, Object> map) {
		Map<String, Object> resultMap = new HashMap<>(16);
		Set<String> sets = map.keySet();
		for (String key : sets) {
			resultMap.put(key.toLowerCase(), map.get(key));
		}
		return resultMap;
	}

	public static Boolean existKey(List<String> feilds, String pKeyName) {
		if (feilds.size() > 0) {
			for (String feild : feilds) {
				if (feild.equals(pKeyName)) {
					return true;
				}
			}
		}
		return false;
	}

	public static List<OnlineDevListDataVO> setDataId(String keyName, List<OnlineDevListDataVO> DevList) {
		keyName = keyName.toLowerCase();
		for (OnlineDevListDataVO dataVo : DevList) {
			Map<String, Object> dataMap = dataVo.getData();
			if (dataMap.get(keyName) != null) {
				dataVo.setId(String.valueOf(dataMap.get(keyName)));
			}
		}
		return DevList;
	}

	public static List<Object> getValueList(List<VisualColumnSearchVO> searchVOList){
		List<Object> valueList = new LinkedList<>();
		for (VisualColumnSearchVO vo : searchVOList){
			String scipKey = vo.getConfig().getScipKey();
			String format;
			switch (scipKey){
				case ScipKeyConsts.MODIFYTIME:
				case ScipKeyConsts.CREATETIME:
				case ScipKeyConsts.DATE:
					JSONArray timeStampArray = (JSONArray) vo.getValue();
					Long o1 =(Long) timeStampArray.get(0);
					Long o2 = (Long) timeStampArray.get(1);
					format = StringUtil.isEmpty(vo.getFormat()) ? "yyyy-MM-dd HH:mm:ss" : vo.getFormat();
					//时间戳转string格式
					String startTime = OnlinePublicUtils.getDateByFormat(o1,format);
					String endTime = OnlinePublicUtils.getDateByFormat(o2,format);
					//处理时间查询条件范围
					endTime=endTime.substring(0,10);
					String firstTimeDate = OnlineDatabaseUtils.getTimeFormat(startTime);
					String lastTimeDate =  OnlineDatabaseUtils.getLastTimeFormat(endTime);
					valueList.add(firstTimeDate);
					valueList.add(lastTimeDate);
					break;
				case ScipKeyConsts.TIME:
					JSONArray timeArray =(JSONArray)vo.getValue();
					String start = String.valueOf(timeArray.get(0));
					String end =String.valueOf(timeArray.get(1));
					valueList.add(start);
					valueList.add(end);
					break;
				case ScipKeyConsts.NUM_INPUT:
				case ScipKeyConsts.CALCULATE:
					List<String> searchArray = (List<String>)vo.getValue();
					Integer firstValue = null;
					Integer secondValue = null;
					for(int i=0;i<searchArray.size();i++){
						String name = searchArray.get(i);
						if(StringUtil.isNotEmpty(name)) {
							if (i == 0) {
								firstValue =Integer.valueOf(name);
							} else {
								secondValue =Integer.valueOf(name);
							}
						}
					}
					if (firstValue != null){
						valueList.add(firstValue);
					}
					if (secondValue != null){
						valueList.add(secondValue);
					}
					break;
				default:
					valueList.add(vo.getValue());
					break;
			}
		}
		return valueList;
	}

	/**
	 * 转换时间格式
	 * @param time
	 * @return
	 */
	public static String getTimeFormat(String time){
		String result;
		switch (time.length()){
			case 16:
				result=time+":00";
				break;
			case 19:
				result=time;
				break;
			case 21:
				result=time.substring(0,time.length()-2);
				break;
			case 10:
				result=time+" 00:00:00";
				break;
			case 8:
				result="2000-01-01 "+time;
				break;
			default:
				result="";
				break;
		}
		return result;
	}

	public static String getLastTimeFormat(String time){
		String result;
		switch (time.length()){
			case 16:
				result=time+":00";
				break;
			case 19:
				result=time;
				break;
			case 10:
				result=time+" 23:59:59";
				break;
			case 8:
				result="2000-01-01 "+time;
				break;
			default:
				result="";
				break;
		}
		return result;
	}

}
