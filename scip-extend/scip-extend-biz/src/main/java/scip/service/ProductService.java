package scip.service;

import com.baomidou.mybatisplus.extension.service.IService;
import scip.model.entity.ProductEntity;
import scip.model.entity.ProductEntryEntity;
import scip.exception.DataException;
import scip.model.product.ProductPagination;

import java.util.List;

/**
 * 销售订单
 * 版本： V1.0.0
 * 版权： scip
 * 作者： scip开发平台组
 * 日期： 2021-07-10 10:40:59
 */
public interface ProductService extends IService<ProductEntity> {

    List<ProductEntity> getList(ProductPagination productPagination);

    ProductEntity getInfo(String id);

    void delete(ProductEntity entity);

    void create(ProductEntity entity, List<ProductEntryEntity> productEntryList ) throws DataException;

    boolean update(String id, ProductEntity entity, List<ProductEntryEntity> productEntryList );

}
