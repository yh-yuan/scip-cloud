package scip.base.fallback;

import scip.base.DataSourceApi;
import scip.database.model.entity.DbLinkEntity;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 调用数据接口Api降级处理
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Component
public class DataSourceApiFallback implements DataSourceApi {


    @Override
    public DbLinkEntity getInfo(String id) {
        return null;
    }

    @Override
    public Object getInfo(String id, String tenantId) {
        return null;
    }

    @Override
    public List<String> getAllTables(String id) {
        return null;
    }
}
