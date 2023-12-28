package scip.form.service;

import com.baomidou.mybatisplus.extension.service.IService;
import scip.exception.WorkFlowException;
import scip.form.entity.LeaveApplyEntity;
import scip.form.model.leaveapply.LeaveApplyForm;

/**
 * 流程表单【请假申请】
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
public interface LeaveApplyService extends IService<LeaveApplyEntity> {

    /**
     * 信息
     *
     * @param id 主键值
     * @return
     */
    LeaveApplyEntity getInfo(String id);

    /**
     * 保存
     *
     * @param id     主键值
     * @param entity 实体对象
     * @throws WorkFlowException 异常
     */
    void save(String id, LeaveApplyEntity entity, LeaveApplyForm form);

    /**
     * 提交
     *
     * @param id     主键值
     * @param entity 实体对象
     * @throws WorkFlowException 异常
     */
    void submit(String id, LeaveApplyEntity entity, LeaveApplyForm form);

    /**
     * 更改数据
     *
     * @param id   主键值
     * @param data 实体对象
     */
    void data(String id, String data);
}
