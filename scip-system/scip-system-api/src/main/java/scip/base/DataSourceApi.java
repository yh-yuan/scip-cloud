package scip.base;

import scip.base.fallback.DataSourceApiFallback;
import scip.database.model.entity.DbLinkEntity;
import scip.utils.FeignName;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

/**
 * 数据连接Api
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 */
@FeignClient(name = FeignName.SYSTEM_SERVER_NAME, fallback = DataSourceApiFallback.class, path = "/DataSource")
public interface DataSourceApi {

    /**
     * 数据连接
     *
     * @param id
     * @return
     */
    @GetMapping("/{id}/info")
    DbLinkEntity getInfo(@PathVariable("id") String id);

    /**
     * 数据连接
     *
     * @param id
     * @return
     */
    @GetMapping("/info/{id}/{tenantId}")
    Object getInfo(@PathVariable("id") String id, @PathVariable("tenantId") String tenantId);

    @GetMapping("/getAllTables/{id}")
    List<String> getAllTables(@PathVariable("id") String id);
}
