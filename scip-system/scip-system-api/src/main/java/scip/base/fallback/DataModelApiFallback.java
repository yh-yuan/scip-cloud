package scip.base.fallback;

import scip.base.DataModelApi;
import scip.database.model.dbtable.DbTableFieldModel;
import scip.exception.DataException;
import org.springframework.stereotype.Component;

import java.util.List;


/**
 *
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Component
public class DataModelApiFallback implements DataModelApi {

    @Override
    public void createTable(List<DbTableFieldModel> dbTable) throws DataException {
        throw new DataException("创建失败");
    }

    @Override
    public void addField(DbTableFieldModel dbTable) throws DataException {
        throw new DataException("创建失败");
    }

    @Override
    public DbTableFieldModel getDbTableModel(String linkId, String table) throws Exception {
        return null;
    }

}
