package scip.base.ZY.fallback;

import org.springframework.stereotype.Component;
import scip.base.ZY.VisualDataFeignClient;
import scip.base.ZY.dto.DataSourceEncryptDTO;
import scip.base.ZY.dto.FeignResponse;

@Component
public class VisualDataFallback implements VisualDataFeignClient {


    @Override
    public FeignResponse dataSourceSaveOrUpdate(DataSourceEncryptDTO data) {
        FeignResponse response = new FeignResponse();
        response.setCode(500);
        response.setMsg("大屏同步数据源接口失败");
        return response;
    }
}
