package scip.model.productgoods;

import io.swagger.annotations.ApiModelProperty;
import scip.base.Pagination;
import lombok.Data;

/**
 *
 * 产品商品
 * @版本： V1.0.0
 * @版权： scip
 * @作者： scip开发平台组
 * @日期： 2021-07-10 15:57:50
 */
@Data
public class ProductgoodsPagination extends Pagination {
    @ApiModelProperty(value = "分类主键")
    private String classifyId;
    @ApiModelProperty(value = "产品编号")
    private String code;
    @ApiModelProperty(value = "产品名称")
    private String fullName;

}
