package scip.base.fallback;

import scip.base.VisualdevApi;
import scip.base.entity.VisualdevEntity;
import org.springframework.stereotype.Component;

/**
 * @author ：scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Component
public class VisualdevApiFallback implements VisualdevApi {
    @Override
    public VisualdevEntity getInfo(String moduleId) {
        return null;
    }
}
