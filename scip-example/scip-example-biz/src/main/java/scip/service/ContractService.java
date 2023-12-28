package scip.service;

import com.baomidou.mybatisplus.extension.service.IService;
import scip.base.Pagination;
import scip.entity.ContractEntity;

import java.util.*;

/**
 *
 * Contract
 * 版本： V3.0.0
 * 版权： 上海建科(https://www.scipsoft.com)
 * 作者： scip
 * 日期： 2020-12-31
 */
public interface ContractService extends IService<ContractEntity> {

    List<ContractEntity> getlist(Pagination pagination);

    ContractEntity getInfo(String id);

    void create(ContractEntity entity);

    void update(String id, ContractEntity entity);

    void delete(ContractEntity entity);
}
