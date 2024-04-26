package scip.form;

import scip.base.ActionResult;
import scip.entity.FlowFormEntity;
import scip.form.fallback.FlowFormApiFallback;
import scip.utils.FeignName;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * api接口
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@FeignClient(name = FeignName.FORM_SERVER_NAME, fallback = FlowFormApiFallback.class, path = "/Form")
public interface FlowFormApi {

    /**
     * 获取表单流程引擎
     * @param flowId
     * @return
     */
    @GetMapping("/getFlowIdList/{flowId}")
    List<FlowFormEntity> getFlowIdList(@PathVariable("flowId") String flowId);

    /**
     * 更新功能表单关联流程id
     */
    @PostMapping("/updateForm")
    void updateForm(@RequestBody FlowFormEntity model);

    /**
     * 流程引用表单保存
     * @param flowId formIds
     * @return
     * @copyright 上海建科
     *
     */
    @PostMapping("/saveFlowIdByFormIds/{flowId}")
    ActionResult saveFlowIdByFormIds(@PathVariable("flowId" ) String flowId, @RequestBody List<String> formIds);


    /**
     * 获取表单详情
     * @param formId
     * @return FlowFormEntity
     * @copyright 上海建科
     *
     */
    @GetMapping("/getById/{formId}")
    FlowFormEntity getById(@PathVariable("formId") String formId);

    /**
     * 修改或保存
     * @param flowFormEntity
     * @copyright 上海建科
     *
     */
    @PostMapping("/saveOrUpdate")
    void saveOrUpdate(@RequestBody FlowFormEntity flowFormEntity);

    @GetMapping("/remobeById")
    void remobeById(@RequestParam("id") String id);
}
