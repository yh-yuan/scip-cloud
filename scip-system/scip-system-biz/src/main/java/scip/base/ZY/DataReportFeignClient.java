package scip.base.ZY;


import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import scip.base.ZY.dto.DataSourceEncryptDTO;
import scip.base.ZY.dto.FeignResponse;
import scip.base.ZY.fallback.DataReportFallback;

/**
 * 调用大屏同步数据源的feign 调用类
 */
@FeignClient(name = "scip-datareport",fallback= DataReportFallback.class)
public interface DataReportFeignClient {

    /**
     * 加密之后的数据源数据
     * @param data
     * @return
     */
    @PostMapping(value = "/jimuReportDataSource/saveOrUpdate")
    FeignResponse saveOrUpdate(@RequestBody DataSourceEncryptDTO data);

    @PostMapping(value = "/jimuReportDataSource/delete")
    FeignResponse delete(@RequestBody DataSourceEncryptDTO data);

}
