package scip.permission;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import scip.FeignConfig;
import scip.permission.entity.GroupEntity;
import scip.permission.fallback.GroupApiFallback;
import scip.permission.model.usergroup.GroupSelectorVO;
import scip.utils.FeignName;

import java.util.List;
import java.util.Map;

/**
 * 获取分组信息Api
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@FeignClient(name = FeignName.PERMISSION_SERVER_NAME, fallback = GroupApiFallback.class, path = "/Group",configuration = FeignConfig.class)
public interface GroupApi {

	/**
	 * 通过id获取分组信息
	 *
	 * @param groupId
	 * @return
	 */
	@GetMapping("/getInfoById/{groupId}")
	GroupEntity getInfoById(@PathVariable("groupId") String groupId);

	@GetMapping("/getGroupMap")
	Map<String, Object> getGroupMap(@RequestParam("type") String type);

	/**
	 * 获取分组管理的下拉框
	 *
	 * @param tenantId 租户ID
	 * @return
	 */
	@GetMapping("/selector")
	List<GroupSelectorVO> selector(@RequestParam("tenantId") String tenantId);

}