package scip.base.fallback;

import scip.base.SystemApi;
import scip.base.entity.SystemEntity;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * @author ：scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Component
public class SystemApiFallback implements SystemApi {
    @Override
    public SystemEntity getMainSystem() {
        return new SystemEntity();
    }

    @Override
    public List<SystemEntity> getList(String keyword, Boolean filterEnableMark) {
        return new ArrayList<>();
    }

    @Override
    public List<SystemEntity> getListByIds(List<String> collect) {
        return new ArrayList<>();
    }

    @Override
    public SystemEntity getInfoById(String systemId) {
        return new SystemEntity();
    }

    @Override
    public SystemEntity getInfoByInterfaceId(String interfaceoauthId) {
        return new SystemEntity();
    }

    @Override
    public List<SystemEntity> getMainSys(List<String> systemIds) {
        return new ArrayList<>();
    }
}
