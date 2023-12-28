package scip.base.fallback;

import scip.base.AreaApi;
import scip.base.entity.ProvinceEntity;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 获取行政区划降级处理
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Component
public class AreaApiFallback implements AreaApi {
    @Override
    public List<ProvinceEntity> getList(String id) {
        return null;
    }

    @Override
    public List<ProvinceEntity> getByIdList(List<String> ids) {
        return new ArrayList<>();
    }

    @Override
    public List<ProvinceEntity> getAllProList() {
        return new ArrayList<>();
    }

    @Override
    public List<ProvinceEntity> getProListBytype(String type) {
        return new ArrayList<>();
    }

    @Override
    public ProvinceEntity getProListBytype(String id, List<String> parentId) {
        return null;
    }
}
