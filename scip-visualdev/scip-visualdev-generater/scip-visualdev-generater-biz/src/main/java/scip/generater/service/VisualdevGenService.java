package scip.generater.service;


import com.baomidou.mybatisplus.extension.service.IService;
import scip.base.entity.VisualdevEntity;
import scip.base.model.DownloadCodeForm;

import java.sql.SQLException;

/**
 *
 * 可视化开发功能表
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
public interface VisualdevGenService extends IService<VisualdevEntity> {

    String codeGengerate(String id, DownloadCodeForm downloadCodeForm) throws Exception;
}

