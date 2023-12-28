package scip.onlinedev.service;

import scip.base.UserInfo;
import scip.base.model.VisualDevJsonModel;
import scip.exception.WorkFlowException;
import scip.onlinedev.model.OnlineDevListModel.VisualColumnSearchVO;
import scip.onlinedev.model.PaginationModel;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 *列表临时接口
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Service
public interface VisualDevListService {


	/**
	 * 无表数据
	 *
	 * @param modelId
	 * @return
	 */
	List<Map<String,Object>> getWithoutTableData(String modelId);

	/**
	 * 有表查询
	 *
	 * @param visualDevJsonModel
	 * @param paginationModel
	 * @return
	 */
	List<Map<String, Object>> getListWithTable(VisualDevJsonModel visualDevJsonModel, PaginationModel paginationModel, UserInfo userInfo, String moduleId, List<VisualColumnSearchVO> searchVOList, List<String> columnPropList);

	/**
	 * 列表数据
	 *
	 * @param visualDevJsonModel
	 * @param paginationModel
	 * @return
	 */
	List<Map<String, Object>> getDataList(VisualDevJsonModel visualDevJsonModel, PaginationModel paginationModel) throws WorkFlowException;


	/**
	 * 无表数据处理
	 *
	 * @param list
	 * @param searchVOList
	 * @param paginationModel
	 * @return
	 */
	List<Map<String, Object>> getList(List<Map<String, Object>> list, List<VisualColumnSearchVO> searchVOList, PaginationModel paginationModel);

	/**
	 * 关联表单列表数据
	 *
	 * @param visualDevJsonModel
	 * @param paginationModel
	 * @return
	 */
	List<Map<String, Object>> getRelationFormList(VisualDevJsonModel visualDevJsonModel, PaginationModel paginationModel);
}
