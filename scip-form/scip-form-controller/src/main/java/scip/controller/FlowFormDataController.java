package scip.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import scip.base.ActionResult;
import scip.exception.WorkFlowException;
import scip.form.FlowFormDataApi;
import scip.model.flow.DataModel;
import scip.model.flow.FlowFormDataModel;
import scip.service.FormDataService;
import scip.util.FlowFormDataUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/FormData")
public class FlowFormDataController implements FlowFormDataApi {

    @Autowired
    private FormDataService formDataService;
    @Autowired
    private FlowFormDataUtil flowFormDataUtil;


    @Override
    @PostMapping("/saveOrUpdate")
    public ActionResult saveOrUpdate(@RequestBody FlowFormDataModel flowFormDataModel) {
        ActionResult result = ActionResult.success();
        try {
            formDataService.saveOrUpdate(flowFormDataModel.getFormId(),flowFormDataModel.getId(),flowFormDataModel.getMap(),flowFormDataModel.getDelegateUser());
        }catch (WorkFlowException e){
            result.setCode(400);
            result.setMessage(e.getMessage());
        }
        return result;
    }

    @Override
    public ActionResult save(DataModel dataModel) throws WorkFlowException {
        flowFormDataUtil.create(dataModel);
        return ActionResult.success();
    }

    @Override
    public ActionResult update(DataModel dataModel) throws WorkFlowException {
        flowFormDataUtil.update(dataModel);
        return ActionResult.success();
    }

//    @Override
//    public Map<String, Object> info(@RequestBody FlowFormDataModel flowFormDataModel) {
//        Map<String, Object> info = formDataService.info(flowFormDataModel.getFormId(),flowFormDataModel.getId());
//        return info;
//    }
    @Override
    public JSONObject info(@RequestBody FlowFormDataModel flowFormDataModel) {
        Map<String, Object> info = formDataService.info(flowFormDataModel.getFormId(),flowFormDataModel.getId());
        return JSON.parseObject(JSON.toJSONString(info));
    }
}
