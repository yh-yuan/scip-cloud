package scip.service;

import com.baomidou.mybatisplus.extension.service.IService;
import scip.model.entity.ProductgoodsEntity;
import scip.model.productgoods.ProductgoodsPagination;

import java.util.List;

/**
 *
 * 产品商品
 * 版本： V1.0.0
 * 版权： scip
 * 作者： scip开发平台组
 * 日期： 2021-07-10 15:57:50
 */
public interface ProductgoodsService extends IService<ProductgoodsEntity> {

    List<ProductgoodsEntity> getGoodList(String type);

    List<ProductgoodsEntity> getList(ProductgoodsPagination productgoodsPagination);

    ProductgoodsEntity getInfo(String id);

    void delete(ProductgoodsEntity entity);

    void create(ProductgoodsEntity entity);

    boolean update( String id, ProductgoodsEntity entity);

}
