package scip.onlinedev.util.onlineDevUtil;

import scip.onlinedev.model.OnlineDevListModel.VisualColumnSearchVO;
import scip.util.StringUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 *
 * 关联表单工具类
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
public class RelationFormUtils {

	/**
	 * 转后后查询
	 * @param dataVOList
	 * @param searchVOList
	 * @return
	 */
	public static List<Map<String, Object>> getRelationListByKeyword(List<Map<String, Object>> dataVOList, List<VisualColumnSearchVO> searchVOList){
		List<Map<String, Object>> passDataList = new ArrayList<>();
		for (Map<String, Object> dataMap : dataVOList){
			int i =0;
			for (VisualColumnSearchVO searchVO : searchVOList){
				String s = String.valueOf(dataMap.get(searchVO.getVModel()));
				if (s.contains(String.valueOf(searchVO.getValue()))){
					i++;
				}
			}
			if (i>0){
				passDataList.add(dataMap);
			}
		}
		return passDataList;
	}
}
