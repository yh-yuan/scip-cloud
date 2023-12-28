package scip.service;

import com.baomidou.mybatisplus.extension.service.IService;
import scip.base.Pagination;
import scip.model.entity.ProductEntryEntity;

import java.util.List;

/**
 *
 * 销售订单明细
 * 版本： V1.0.0
 * 版权： scip
 * 作者： scip开发平台组
 * 日期： 2021-07-10 10:40:59
 */
public interface ProductEntryService extends IService<ProductEntryEntity> {

    List<ProductEntryEntity> getProductentryEntityList(String id);

    List<ProductEntryEntity> getProductentryEntityList(Pagination pagination);
}
