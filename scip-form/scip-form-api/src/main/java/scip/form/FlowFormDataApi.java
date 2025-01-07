package scip.form;

import com.alibaba.fastjson.JSONObject;
import scip.base.ActionResult;
import scip.exception.WorkFlowException;
import scip.form.fallback.FlowFormDataApiFallback;
import scip.model.flow.DataModel;
import scip.model.flow.FlowFormDataModel;
import scip.utils.FeignName;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(name = FeignName.FORM_SERVER_NAME, fallback = FlowFormDataApiFallback.class, path = "/FormData")
public interface FlowFormDataApi {

    @PostMapping("/saveOrUpdate")
    ActionResult saveOrUpdate(@RequestBody FlowFormDataModel flowFormDataModel);

    @PostMapping("/save")
    ActionResult save(@RequestBody DataModel dataModel) throws WorkFlowException;

    @PostMapping("/update")
    ActionResult update(@RequestBody DataModel dataModel) throws WorkFlowException;

//    @PostMapping("/info")
//    Map<String, Object> info(@RequestBody FlowFormDataModel flowFormDataModel);

    @PostMapping("/info")
    JSONObject info(@RequestBody FlowFormDataModel flowFormDataModel);
}
