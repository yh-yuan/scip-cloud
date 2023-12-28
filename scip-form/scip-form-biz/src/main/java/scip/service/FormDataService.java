package scip.service;

import scip.exception.DataException;
import scip.exception.WorkFlowException;
import scip.permission.entity.UserEntity;

import java.sql.SQLException;
import java.util.Map;

/**
 * 表单数据操作
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
public interface FormDataService{

	/**
	 * 新增
	 *
	 * @param formId 表单id
	 * @param id     主键id
	 * @param map 数据
	 * @return ignore
	 */
	void create(String formId, String id, Map<String, Object> map) throws Exception;

	/**
	 * 修改
	 *
	 * @param formId 表单id
	 * @param id     主键id
	 * @param map 数据
	 * @return ignore
	 */
	void update(String formId, String id, Map<String, Object> map) throws WorkFlowException, SQLException, DataException;


	void saveOrUpdate(String formId, String id, Map<String, Object> map, UserEntity delegateUser) throws WorkFlowException;

	/**
	 * 删除
	 *
	 * @param formId 表单id
	 * @param id     主键id
	 * @return ignore
	 */
	boolean delete(String formId, String id) throws Exception;

	/**
	 * 信息
	 *
	 * @param formId 表单id
	 * @param id     主键id
	 * @return ignore
	 */
	Map<String, Object> info(String formId, String id);
}
