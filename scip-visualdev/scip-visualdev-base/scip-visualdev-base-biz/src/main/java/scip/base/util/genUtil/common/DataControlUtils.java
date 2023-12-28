package scip.base.util.genUtil.common;

import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Function;
import com.google.common.base.Predicate;
import scip.model.visualJson.FieLdsModel;
import scip.util.JsonUtil;
import scip.util.visiual.ScipKeyConsts;


import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 代码生成器数据处理工具类
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
public class DataControlUtils {

	/**
	 * 将字符串的首字母转大写
	 * @param name 需要转换的字符串
	 * @return
	 */
	public static String captureName(String name) {
		char[] ch = name.toCharArray();
		for (int i = 0; i < ch.length; i++) {
			if (i == 0) {
				ch[0] = Character.toUpperCase(ch[0]);
			}
		}
		StringBuffer a = new StringBuffer();
		a.append(ch);
		return a.toString();

	}

	public static String initialLowercase(String name) {
		char[] ch = name.toCharArray();
		for (int i = 0; i < ch.length; i++) {
			if (i == 0) {
				ch[0] = Character.toLowerCase(ch[0]);
			}
		}
		StringBuffer a = new StringBuffer();
		a.append(ch);
		return a.toString();
	}

	 public static String getPlaceholder(String scipKey){
			String placeholderName = "请选择";
			switch (scipKey){
				case ScipKeyConsts.BILLRULE:
				case ScipKeyConsts.MODIFYUSER:
				case ScipKeyConsts.CREATEUSER:
				case ScipKeyConsts.COM_INPUT:
				case ScipKeyConsts.TEXTAREA:
					placeholderName = "请输入";
					break;
				default:
					break;
			}
			return placeholderName;
	 }

	/**
	 * 去重
	 * @param keyExtractor
	 * @param <T>
	 * @return
	 */
	public static <T> Predicate<T> distinctByKey(Function<? super T, ?> keyExtractor) {
		Map<Object,Boolean> seen = new ConcurrentHashMap<>();
		return t -> seen.putIfAbsent(keyExtractor.apply(t), Boolean.TRUE) == null;
	}

	public static FieLdsModel setAbleIDs(FieLdsModel fieLdsModel){
		if (fieLdsModel.getAbleDepIds()!= null){
			fieLdsModel.setAbleDepIds(JSONObject.toJSONString(fieLdsModel.getAbleDepIds()));
		}
		if (fieLdsModel.getAblePosIds()!= null){
			fieLdsModel.setAblePosIds(JSONObject.toJSONString(fieLdsModel.getAblePosIds()));
		}
		if (fieLdsModel.getAbleUserIds()!= null){
			fieLdsModel.setAbleUserIds(JSONObject.toJSONString(fieLdsModel.getAbleUserIds()));
		}
		if (fieLdsModel.getAbleRoleIds()!= null){
			fieLdsModel.setAbleRoleIds(JSONObject.toJSONString(fieLdsModel.getAbleRoleIds()));
		}
		if (fieLdsModel.getAbleGroupIds()!= null){
			fieLdsModel.setAbleGroupIds(JSONObject.toJSONString(fieLdsModel.getAbleGroupIds()));
		}
		if (fieLdsModel.getAbleIds()!= null){
			fieLdsModel.setAbleIds(JSONObject.toJSONString(fieLdsModel.getAbleIds()));
		}
		return fieLdsModel;
	}
}
