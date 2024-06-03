package scip.permission.fallback;

import scip.exception.DataException;
import scip.permission.PositionApi;
import scip.permission.entity.PositionEntity;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 获取岗位信息Api降级处理
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Component
public class PositionApiFallback implements PositionApi {

    @Override
    public List<PositionEntity> getList() {
        return new ArrayList<>();
    }

    @Override
    public PositionEntity queryInfoById(String id) {
        return null;
    }

    @Override
    public List<PositionEntity> getPositionName(List<String> posiList) {
        return new ArrayList<>();
    }

    @Override
    public PositionEntity getByFullName(String fullName) {
        return null;
    }

    @Override
    public Map<String, Object> getPosMap(String type) {
        return new HashMap<>();
    }

}
