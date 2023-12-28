package scip.base;

import scip.base.entity.VisualdevEntity;
import scip.base.fallback.VisualdevApiFallback;
import scip.utils.FeignName;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * @author ：scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@FeignClient(name = FeignName.VUSUALDEV_SERVER_NAME , fallback = VisualdevApiFallback.class, path = "/Base")
public interface VisualdevApi {

    @GetMapping("/getInfo/{moduleId}")
    VisualdevEntity getInfo(@PathVariable("moduleId") String moduleId);

}
