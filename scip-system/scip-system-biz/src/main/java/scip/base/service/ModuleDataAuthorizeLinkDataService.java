package scip.base.service;

import com.baomidou.mybatisplus.extension.service.IService;
import scip.base.entity.ModuleDataAuthorizeLinkEntity;


/**
 * 数据权限配置
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
public interface ModuleDataAuthorizeLinkDataService extends IService<ModuleDataAuthorizeLinkEntity> {
	/**
	 * 根据菜单id获取数据连接
	 * @param menuId
	 * @return
	 */
	ModuleDataAuthorizeLinkEntity getLinkDataEntityByMenuId(String menuId,String type);

}
