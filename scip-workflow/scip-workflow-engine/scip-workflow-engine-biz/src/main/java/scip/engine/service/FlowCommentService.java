package scip.engine.service;

import com.baomidou.mybatisplus.extension.service.IService;
import scip.engine.entity.FlowCommentEntity;
import scip.engine.model.flowcomment.FlowCommentPagination;

import java.util.List;

/**
 * 流程评论
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 */
public interface FlowCommentService extends IService<FlowCommentEntity> {

    /**
     * 列表
     *
     * @param pagination 请求参数
     * @return
     */
    List<FlowCommentEntity> getlist(FlowCommentPagination pagination);

    /**
     * 信息
     *
     * @param id 主键值
     * @return
     */
    FlowCommentEntity getInfo(String id);

    /**
     * 创建
     *
     * @param entity 实体对象
     */
    void create(FlowCommentEntity entity);

    /**
     * 更新
     *
     * @param id     主键值
     * @param entity 实体对象
     * @return
     */
    void update(String id, FlowCommentEntity entity);

    /**
     * 删除
     *
     * @param entity 实体对象
     * @return
     */
    void delete(FlowCommentEntity entity);
}
