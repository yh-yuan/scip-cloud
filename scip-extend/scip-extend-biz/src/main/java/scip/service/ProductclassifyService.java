package scip.service;

import com.baomidou.mybatisplus.extension.service.IService;
import scip.model.entity.ProductclassifyEntity;

import java.util.List;

/**
 *
 * 产品分类
 * 版本： V1.0.0
 * 版权： scip
 * 作者： scip开发平台组
 * 日期： 2021-07-10 14:34:04
 */
public interface ProductclassifyService extends IService<ProductclassifyEntity> {

    List<ProductclassifyEntity> getList();

    ProductclassifyEntity getInfo(String id);

    void delete(ProductclassifyEntity entity);

    void create(ProductclassifyEntity entity);

    boolean update( String id, ProductclassifyEntity entity);
    
}
