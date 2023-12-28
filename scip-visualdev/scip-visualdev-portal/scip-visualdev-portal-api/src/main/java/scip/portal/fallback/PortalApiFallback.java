package scip.portal.fallback;

import scip.portal.PortalApi;
import scip.portal.model.PortalSelectModel;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 可视化门户
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Component
public class PortalApiFallback implements PortalApi {
    @Override
    public List<PortalSelectModel> getList(String type) {
        return new ArrayList<>();
    }
}
