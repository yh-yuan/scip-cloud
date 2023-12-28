package scip.model.flow;

import scip.base.UserInfo;
import scip.database.model.entity.DbLinkEntity;
import scip.model.visualJson.FieLdsModel;
import scip.model.visualJson.TableModel;
import scip.permission.entity.UserEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DataModel {
    private Map<String, Object> dataNewMap;
    private List<FieLdsModel> fieLdsModelList;
    private List<TableModel> tableModelList;
    private String mainId;
    private DbLinkEntity link;
    private Boolean convert;
    private Boolean isOracle;
    private UserEntity userEntity;
    //是否开启安全锁
    private Boolean concurrencyLock = false;
    private Integer primaryKeyPolicy = 1;
    private UserInfo userInfo;
}
