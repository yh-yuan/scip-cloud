package scip.base;

import scip.base.fallback.DataModelApiFallback;
import scip.database.model.dbtable.DbTableFieldModel;
import scip.utils.FeignName;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;


/**
 * @author ：scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@FeignClient(name = FeignName.SYSTEM_SERVER_NAME , fallback = DataModelApiFallback.class, path = "/DataModel")
public interface DataModelApi {

    @PostMapping("/createTable")
    void createTable(@RequestBody List<DbTableFieldModel> dbTable) throws Exception;

    @PostMapping("/addField")
    void addField(@RequestBody DbTableFieldModel dbTable) throws Exception;

    @GetMapping("/getDbTableModel/{linkId}/{table}")
    DbTableFieldModel getDbTableModel(@PathVariable("linkId") String linkId,@PathVariable("table") String table) throws Exception;
}
