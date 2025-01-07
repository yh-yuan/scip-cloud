package scip.form.fallback;

import com.alibaba.fastjson.JSONObject;
import scip.base.ActionResult;
import scip.form.FlowFormDataApi;
import scip.model.flow.DataModel;
import scip.model.flow.FlowFormDataModel;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * api接口
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Component
public class FlowFormDataApiFallback implements FlowFormDataApi {

     @Override
     public ActionResult saveOrUpdate(FlowFormDataModel flowFormDataModel) {
          return ActionResult.fail("调用失败");
     }

     @Override
     public ActionResult save(DataModel dataModel) {
          return ActionResult.fail("调用失败");
     }

     @Override
     public ActionResult update(DataModel dataModel) {
          return ActionResult.fail("调用失败");
     }

//     @Override
//     public Map<String, Object> info(FlowFormDataModel flowFormDataModel) {
//          return new HashMap<>();
//     }
     @Override
     public JSONObject info(FlowFormDataModel flowFormDataModel) {
          return new JSONObject();
     }
}
