package scip.form.fallback;

import scip.base.ActionResult;
import scip.entity.FlowFormEntity;
import scip.form.FlowFormApi;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * api接口
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Component
public class FlowFormApiFallback implements FlowFormApi {


    @Override
    public List<FlowFormEntity> getFlowIdList(String flowId) {
        return new ArrayList<>();
    }

    @Override
    public void updateForm(FlowFormEntity model) {

    }

    @Override
    public ActionResult saveFlowIdByFormIds(String flowId, List<String> formIds) {
        return null;
    }

    @Override
    public FlowFormEntity getById(String formId) {
        return null;
    }

    @Override
    public void saveOrUpdate(FlowFormEntity flowFormEntity) {

    }

    @Override
    public void remobeById(String id) {

    }
}
