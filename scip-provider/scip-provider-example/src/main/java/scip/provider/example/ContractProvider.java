package scip.provider.example;

import scip.entity.ContractEntity;

/**
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
public interface ContractProvider {

    /**
     * 获取详情
     * @param id
     * @return
     */
    ContractEntity getInfo(String id);

}
