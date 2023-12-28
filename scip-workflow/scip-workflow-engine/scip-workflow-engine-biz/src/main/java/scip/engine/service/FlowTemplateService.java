package scip.engine.service;

import com.baomidou.mybatisplus.extension.service.IService;
import scip.engine.entity.FlowEngineVisibleEntity;
import scip.engine.entity.FlowTemplateEntity;
import scip.engine.entity.FlowTemplateJsonEntity;
import scip.engine.model.flowdelegate.FlowDelegateStartPagination;
import scip.engine.model.flowengine.FlowPagination;
import scip.engine.model.flowengine.PaginationFlowEngine;
import scip.engine.model.flowtemplate.FlowExportModel;
import scip.engine.model.flowtemplate.FlowTemplatVO;
import scip.engine.model.flowtemplate.FlowTemplateListVO;
import scip.exception.WorkFlowException;

import java.util.List;

/**
 * 流程引擎
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
public interface FlowTemplateService extends IService<FlowTemplateEntity> {

    /**
     * 分页列表
     *
     * @param pagination 分页
     * @return
     */
    List<FlowTemplateEntity> getPageList(FlowPagination pagination);

    /**
     * 不分页数据
     *
     * @param pagination 分页
     * @return
     */
    List<FlowTemplateEntity> getList(PaginationFlowEngine pagination);

    /**
     * 信息
     *
     * @param id 主键值
     * @return
     * @throws WorkFlowException 异常
     */
    FlowTemplateEntity getInfo(String id) throws WorkFlowException;

    /**
     * 验证名称
     *
     * @param fullName 名称
     * @param id       主键值
     * @return
     */
    boolean isExistByFullName(String fullName, String id);

    /**
     * 验证编码
     *
     * @param enCode 编码
     * @param id     主键值
     * @return
     */
    boolean isExistByEnCode(String enCode, String id);

    /**
     * 创建
     *
     * @param entity 实体对象
     */
    void create(FlowTemplateEntity entity, FlowTemplateJsonEntity templatejson) throws WorkFlowException;

    /**
     * 更新
     *
     * @param id     主键值
     * @param entity 实体对象
     * @return
     */
    FlowTemplatVO updateVisible(String id, FlowTemplateEntity entity, FlowTemplateJsonEntity templatejson) throws WorkFlowException;

    /**
     * 更新
     *
     * @param id     主键值
     * @param entity 实体对象
     * @return
     */
    boolean update(String id, FlowTemplateEntity entity) throws WorkFlowException;

    /**
     * 复制
     *
     * @param entity 实体对象
     */
    void copy(FlowTemplateEntity entity, FlowTemplateJsonEntity templateJsonEntity) throws WorkFlowException;

    /**
     * 删除
     */
    void delete(FlowTemplateEntity entity) throws WorkFlowException;

    /**
     * 导入创建
     *
     * @param id 导出主键
     */
    FlowExportModel exportData(String id) throws WorkFlowException;

    /**
     * 工作流导入
     *
     * @param entity      实体对象
     * @param visibleList 可见
     * @return
     * @throws WorkFlowException
     */
    void ImportData(FlowTemplateEntity entity, FlowTemplateJsonEntity templateJson, List<FlowEngineVisibleEntity> visibleList) throws WorkFlowException;

    /**
     * 流程设计列表
     *
     * @param pagination
     * @param isList
     * @return
     */
    List<FlowTemplateListVO> getTreeList(PaginationFlowEngine pagination, boolean isList);

    /**
     * 列表
     *
     * @return
     */
    List<FlowTemplateEntity> getFlowFormList();

    /**
     * 查询引擎
     *
     * @param id 主键值
     * @return
     */
    List<FlowTemplateEntity> getFlowList(List<String> id);

    /**
     * 信息
     *
     * @param code 主键值
     * @return
     * @throws WorkFlowException 异常
     */
    FlowTemplateEntity getFlowIdByCode(String code) throws WorkFlowException;

    /**
     * 列表
     *
     * @param pagination 分页对象
     * @param isPage     是否分页
     * @return
     */
    List<FlowTemplateEntity> getListAll(FlowPagination pagination, boolean isPage);

    /**
     * 列表
     *当isAll为true时，可查询全部。为false不可查询全部。
     * @param pagination 分页对象
     * @param listAll     是否查询列表
     * @return
     */
    List<FlowTemplateEntity> getListByFlowIds(FlowDelegateStartPagination pagination, List<String> listAll, Boolean isAll, Boolean isPage, String userId);
}
