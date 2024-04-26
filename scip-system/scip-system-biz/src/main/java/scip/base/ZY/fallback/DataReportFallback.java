package scip.base.ZY.fallback;

import org.springframework.stereotype.Component;
import scip.base.ZY.DataReportFeignClient;
import scip.base.ZY.dto.DataSourceEncryptDTO;
import scip.base.ZY.dto.FeignResponse;

@Component
public class DataReportFallback implements DataReportFeignClient {


    @Override
    public FeignResponse saveOrUpdate(DataSourceEncryptDTO data) {
        FeignResponse response = new FeignResponse();
        response.setCode(500);
        response.setMsg("报表同步数据源接口失败");
        return response;
    }

    @Override
    public FeignResponse delete(DataSourceEncryptDTO data) {
        FeignResponse response = new FeignResponse();
        response.setCode(500);
        response.setMsg("报表同步数据源接口失败");
        return response;
    }
}
