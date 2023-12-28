package scip.service;

import com.baomidou.mybatisplus.extension.service.IService;
import scip.base.Pagination;
import scip.model.entity.CustomerEntity;

import java.util.List;

/**
 *
 * 客户信息
 * 版本： V1.0.0
 * 版权： scip
 * 作者： scip开发平台组
 * 日期： 2021-07-10 14:09:05
 */
public interface CustomerService extends IService<CustomerEntity> {

    List<CustomerEntity> getList(Pagination pagination);

    CustomerEntity getInfo(String id);

    void delete(CustomerEntity entity);

    void create(CustomerEntity entity);

    boolean update( String id, CustomerEntity entity);
    
}
