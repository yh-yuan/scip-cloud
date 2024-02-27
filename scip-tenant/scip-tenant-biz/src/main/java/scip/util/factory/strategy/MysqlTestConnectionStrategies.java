package scip.util.factory.strategy;

import scip.model.TenantLinkModel;
import scip.util.JdbcUtil;
import scip.util.ParamReplaceUtil;
import scip.util.factory.TestConnectionFactory;
import org.apache.commons.lang3.StringUtils;

/**
 * 抽象类
 *
 * @author ：scip
 * @version: V3.1.0
 * @copyright scip
 * @date ：2022/4/2 9:11
 */
public class MysqlTestConnectionStrategies implements TestConnectionFactory {

    public final static String DBTYPE = "mysql";

    @Override
    public boolean testConnection(TenantLinkModel model) {
        String url = "";
        if (model != null) {
            if (StringUtils.isNotEmpty(model.getConnectionStr())) {
                url = model.getConnectionStr();
            } else {
                url = "jdbc:mysql://{host}:{port}/{dbname}";
                url = ParamReplaceUtil.replaceHost(url, model.getHost());
                url = ParamReplaceUtil.replacePort(url, model.getPort());
                url = ParamReplaceUtil.replaceDbname(url, model.getServiceName());
            }
            return JdbcUtil.testConn("com.mysql.cj.jdbc.Driver", model.getUserName(), model.getPassword(), url);
        }
        return false;
    }

}
