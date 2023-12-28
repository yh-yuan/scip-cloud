package scip.onlinedev.service;

import scip.base.entity.VisualdevEntity;
import scip.onlinedev.model.VisualdevModelDataInfoVO;

/**
 *
 * 功能设计表单数据
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
public interface VisualDevInfoService {

	/**
	 *	编辑页数据回显
	 * @param id 主键id
	 * @param visualdevEntity 可视化实体
	 * @return
	 */
	VisualdevModelDataInfoVO getEditDataInfo(String id, VisualdevEntity visualdevEntity);

	/**
	 * 详情页数据
	 * @param id
	 * @param visualdevEntity
	 * @return
	 */
	VisualdevModelDataInfoVO getDetailsDataInfo(String id, VisualdevEntity visualdevEntity);
}
