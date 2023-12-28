package scip.base.service;

import com.baomidou.mybatisplus.extension.service.IService;
import scip.base.UserInfo;
import scip.base.entity.AdvancedQueryEntity;

import java.util.List;

/**
 *
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */

public interface AdvancedQueryService extends IService<AdvancedQueryEntity> {

	void create(AdvancedQueryEntity advancedQueryEntity);

	AdvancedQueryEntity getInfo(String id,String userId);

	List<AdvancedQueryEntity> getList(String moduleId, UserInfo userInfo);
}
