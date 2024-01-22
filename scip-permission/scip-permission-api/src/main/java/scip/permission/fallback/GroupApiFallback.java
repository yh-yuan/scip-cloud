package scip.permission.fallback;

import org.springframework.stereotype.Component;
import scip.permission.GroupApi;
import scip.permission.entity.GroupEntity;
import scip.permission.model.usergroup.GroupSelectorVO;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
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

	@Override
	public List<GroupSelectorVO> selector(String tenantId) {
		return new ArrayList<>();
	}
}
