package scip.form.service.impl;

import com.baomidou.dynamic.datasource.annotation.DSTransactional;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import scip.engine.util.ServiceAllUtil;
import scip.form.entity.LeaveApplyEntity;
import scip.form.mapper.LeaveApplyMapper;
import scip.form.model.leaveapply.LeaveApplyForm;
import scip.form.service.LeaveApplyService;
import scip.util.JsonUtil;
import scip.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 流程表单【请假申请】
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Service
public class LeaveApplyServiceImpl extends ServiceImpl<LeaveApplyMapper, LeaveApplyEntity> implements LeaveApplyService {

    @Autowired
    private ServiceAllUtil serviceAllFlowUtil;

    @Override
    public LeaveApplyEntity getInfo(String id) {
        QueryWrapper<LeaveApplyEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(LeaveApplyEntity::getId, id);
        return this.getOne(queryWrapper);
    }

    @Override
    @DSTransactional
    public void save(String id, LeaveApplyEntity entity, LeaveApplyForm form) {
        //表单信息
        if (StringUtil.isEmpty(entity.getId())) {
            entity.setId(id);
            this.save(entity);
            serviceAllFlowUtil.useBillNumber("WF_LeaveApplyNo");
        } else {
            entity.setId(id);
            this.updateById(entity);
        }
    }

    @Override
    @DSTransactional
    public void submit(String id, LeaveApplyEntity entity, LeaveApplyForm form)  {
        //表单信息
        if (StringUtil.isEmpty(entity.getId())) {
            entity.setId(id);
            this.save(entity);
            serviceAllFlowUtil.useBillNumber("WF_LeaveApplyNo");
        } else {
            entity.setId(id);
            this.updateById(entity);
        }
    }

    @Override
    public void data(String id, String data) {
        LeaveApplyForm leaveApplyForm = JsonUtil.getJsonToBean(data, LeaveApplyForm.class);
        LeaveApplyEntity entity = JsonUtil.getJsonToBean(leaveApplyForm, LeaveApplyEntity.class);
        entity.setId(id);
        this.saveOrUpdate(entity);
    }

}
