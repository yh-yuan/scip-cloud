package scip.service;

import com.baomidou.mybatisplus.extension.service.IService;
import scip.base.ActionResult;
import scip.entity.FlowFormEntity;
import scip.exception.WorkFlowException;
import scip.model.flow.FlowTempInfoModel;
import scip.model.form.FlowFormPage;

import java.util.List;

/**
 * 流程设计
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
public interface FlowFormService extends IService<FlowFormEntity> {

    /**
     * 判断名称是否重复
     *
     * @param fullName 名称
     * @param id       主键
     * @return ignore
     */
    boolean isExistByFullName(String fullName, String id);

    /**
     * 判断code是否重复
     *
     * @param enCOde 名称
     * @param id       主键
     * @return ignore
     */
    boolean isExistByEnCOde(String enCOde, String id);
    /**
     * 创建
     * @param
     * @return
     * @copyright 上海建科
     *
     */
    Boolean create(FlowFormEntity entity) throws WorkFlowException;

    /**
     * 修改
     * @param
     * @return
     * @copyright 上海建科
     *
     */
    Boolean update(FlowFormEntity entity) throws Exception;
    /**
     * 查询列表
     * @param
     * @return
     * @copyright 上海建科
     *
     */
    List<FlowFormEntity> getList(FlowFormPage flowFormPage);
    /**
     * 查询列表
     * @param
     * @return
     * @copyright 上海建科
     *
     */
    List<FlowFormEntity> getListForSelect(FlowFormPage flowFormPage);
    /**
     * 发布/回滚
     * @param isRelease 是否发布：1-发布 0-回滚
     * @return
     * @copyright 上海建科
     *
     */
    ActionResult release(String id, Integer isRelease) throws WorkFlowException ;
    /**
     * 复制表单
     * @param
     * @return
     * @copyright 上海建科
     *
     */
    boolean copyForm(String id);
    /**
     * 导入表单
     * @param
     * @return
     * @copyright 上海建科
     *
     */
    ActionResult ImportData(FlowFormEntity entity) throws WorkFlowException;

    /**
     * 获取表单流程引擎
     * @param flowId
     * @return
     */
    List<FlowFormEntity> getFlowIdList(String flowId);

    /**
     * 获取流程信息
     * @param id
     * @return
     */
    FlowTempInfoModel getFormById(String id) throws WorkFlowException;

    /**
     * 修改流程的引擎id
     * @param entity
     */
    void updateForm(FlowFormEntity entity);

}
