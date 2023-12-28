package scip.base.model.dbsync;

import scip.database.model.dbtable.DbTableFieldModel;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 类功能
 *
 * @author scip YanYu
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class DbSyncVo {

    /**
     * 验证结果
     */
    private Boolean checkDbFlag;

    /**
     * 表集合
     */
    private List<DbTableFieldModel> tableList;

    /**
     * 转换规则
     */
    private Map<String, List<String>> convertRuleMap;

}
