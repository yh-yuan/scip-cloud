package scip.permission;

import scip.permission.entity.GroupEntity;
import scip.permission.fallback.GroupApiFallback;
import scip.utils.FeignName;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 获取分组信息Api
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@FeignClient(name = FeignName.PERMISSION_SERVER_NAME, fallback = GroupApiFallback.class, path = "/Group")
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
}
