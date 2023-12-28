package scip.portal.service;

import com.baomidou.mybatisplus.extension.service.IService;
import scip.portal.model.PortalPagination;
import scip.portal.entity.PortalEntity;
import scip.portal.model.PortalSelectModel;

import java.util.List;


/**
 *
 * base_portal
 * 版本： V3.0.0
 * 版权： 上海建科
 * 作者： 管理员/admin
 * 日期： 2020-10-21 14:23:30
 *
 */

public interface PortalService extends IService<PortalEntity> {

    List<PortalEntity> getList(PortalPagination pagination);

    List<PortalEntity> getList();

    List<PortalEntity> getListAll(String enabledMark);

    PortalEntity getInfo(String id);

    void create(PortalEntity entity);

    boolean update(String id, PortalEntity entity);

    void delete(PortalEntity entity);

    List<PortalSelectModel> getList(String type);


}
