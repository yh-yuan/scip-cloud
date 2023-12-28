package scip.base.service;


import com.baomidou.mybatisplus.extension.service.IService;
import scip.base.entity.VisualdevReleaseEntity;


/**
 *
 * @version V1.0.0
 * @copyright scip
 * @author scip
 *
 */
public interface VisualdevReleaseService extends IService<VisualdevReleaseEntity> {

    long beenReleased(String id);

}

