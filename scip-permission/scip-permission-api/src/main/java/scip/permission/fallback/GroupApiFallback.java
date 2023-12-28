package scip.permission.fallback;

import scip.permission.GroupApi;
import scip.permission.entity.GroupEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.HashMap;
import java.util.Map;

@Component
public class GroupApiFallback implements GroupApi {
	@Override
	public GroupEntity getInfoById(String groupId) {
		return new GroupEntity();
	}

	@Override
	public Map<String, Object> getGroupMap(String type) {
		return new HashMap<>();
	}
}
