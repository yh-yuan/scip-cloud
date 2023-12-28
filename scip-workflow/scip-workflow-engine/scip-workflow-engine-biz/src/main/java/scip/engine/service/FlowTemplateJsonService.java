package scip.engine.service;

import com.baomidou.mybatisplus.extension.service.IService;
import scip.engine.entity.FlowTemplateJsonEntity;
import scip.engine.model.flowtemplatejson.FlowTemplateJsonPage;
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
public interface FlowTemplateJsonService extends IService<FlowTemplateJsonEntity> {

    /**
     *
     * @return
     */
    List<FlowTemplateJsonEntity>  getMonitorList();
    /**
     * 列表
     *
     * @return
     */
    List<FlowTemplateJsonEntity> getTemplateList(List<String> id);

    /**
     * 列表
     *
     * @return
     */
    List<FlowTemplateJsonEntity> getTemplateJsonList(List<String> id);

    /**
     * 分页列表
     * @param page
     * @return
     */
    List<FlowTemplateJsonEntity> getListPage(FlowTemplateJsonPage page);

    /**
     * 获取主版本
     * @param id
     * @return
     */
    FlowTemplateJsonEntity getIsMain(String id) throws WorkFlowException;

    /**
     * 获取主版本
     * @param id
     * @return
     */
    List<FlowTemplateJsonEntity> getMainList(List<String> id);

    /**
     * 获取主版本
     * @param id
     * @return
     */
    FlowTemplateJsonEntity getInfo(String id) throws WorkFlowException;

    /**
     * 创建
     *
     * @param entity 实体对象
     */
    void create(FlowTemplateJsonEntity entity);

    /**
     * 更新
     *
     * @param id     主键值
     * @param entity 实体对象
     * @return
     */
    void update(String id, FlowTemplateJsonEntity entity);

    /**
     * 删除
     * @param entity
     */
    void delete(FlowTemplateJsonEntity entity);

    /**
     * 删除表单id
     * @param entity
     */
    void deleteFormFlowId(FlowTemplateJsonEntity entity);

    /**
     * 查询主版本流程
     * @return
     */
    List<FlowTemplateJsonEntity> getListAll(List<String> id);

    /**
     * 设置主版本
     * @param id
     */
    void templateJsonMajor(String id) throws WorkFlowException;

    /**
     * 表单被流程引用
     * @copyright 上海建科
     *
     */
    List<FlowTemplateJsonEntity> getListByFormId(String formId);

    /**
     * 获取消息发送配置id
     * @param engine
     * @return
     */
    List<String> sendMsgConfigList(FlowTemplateJsonEntity engine);


}
