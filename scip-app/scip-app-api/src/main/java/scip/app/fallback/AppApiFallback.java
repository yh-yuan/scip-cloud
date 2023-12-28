package scip.app.fallback;

import scip.app.AppApi;
import scip.entity.AppDataEntity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * api接口
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Component
@Slf4j
public class AppApiFallback implements AppApi {

    @Override
    public void deleObject(String id) {

    }

    @Override
    public AppDataEntity getData(String id) {
        return null;
    }

    @Override
    public void updateData(AppDataEntity appDataEntity) {

    }
}
