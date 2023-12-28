package scip.message.model.sendconfigrecord;


import lombok.Data;
import scip.base.Pagination;
import java.util.List;

/**
 *
 * 
 * @版本： V3.2.0
 * @版权： scip
 * @作者： scip开发平台组
 * @日期： 2022-09-21
 */
@Data
public class SendConfigRecordPagination extends Pagination {

	private String selectKey;

	private String json;

	private String dataType;

	private String superQueryJson;


        /** 消息来源 */
        private String messageSource;
	/**
    * 菜单id
    */
	private String menuId;
}