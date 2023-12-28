package scip.base.fallback;

import scip.base.DataInterFaceApi;
import scip.base.ActionResult;
import scip.base.entity.DataInterfaceEntity;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 调用数据接口Api降级处理
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Component
public class DataInterFaceApiFallback implements DataInterFaceApi {

    @Override
    public DataInterfaceEntity getDataInterfaceInfo(String id, String tenantId) {
        return null;
    }

    @Override
    public ActionResult getDataInterfaceInfo(String id, Map<String, String> parameterMap) {
        return ActionResult.fail("调用失败");
    }

    @Override
    public ActionResult getDataInterfaceInfo(String id) {
        return ActionResult.fail("调用失败");
    }

    @Override
    public ActionResult invokeById(String id, String tenantId, Map<String, String> map) {
        return null;
    }
}
