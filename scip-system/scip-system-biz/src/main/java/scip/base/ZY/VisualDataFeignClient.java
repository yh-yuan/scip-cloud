package scip.base.ZY;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import scip.base.ZY.dto.DataSourceEncryptDTO;
import scip.base.ZY.dto.FeignResponse;
import scip.base.ZY.fallback.VisualDataFallback;

@FeignClient(name = "scip-visualdata", fallback = VisualDataFallback.class)
public interface VisualDataFeignClient {
    @PostMapping(value = "/datasource/saveOrUpdate")
    FeignResponse dataSourceSaveOrUpdate(@RequestBody DataSourceEncryptDTO data);
}
