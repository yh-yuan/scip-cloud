package scip.service;

import com.baomidou.mybatisplus.extension.service.IService;
import scip.TenantEntity;
import scip.model.TenantDeForm;
import scip.model.TenantLinkModel;
import scip.model.TenantPage;

import java.util.List;

/**
 *
 * baseTenant
 * 版本： V3.1.0
 * 版权： scip
 * 作者： scip
 * 日期： 2020-12-17 16:09:07
 */
public interface TenantService extends IService<TenantEntity> {

    /**
     * 获取列表
     * @param tenantPage
     * @return
     */
    List<TenantEntity> getList(TenantPage tenantPage);

    /**
     * 根据id获取信息
     * @param id
     * @return
     */
    TenantEntity getInfo(String id);

    /**
     * 获取租户号码
     * @param id
     * @return
     */
    TenantEntity getInfoByEnCode(String id);

    /**
     * 删除
     * @param entity
     * @param deForm
     */
    void delete(TenantEntity entity, TenantDeForm deForm);

    /**
     * 创建
     * @param entity
     * @param linkList
     */
    void create(TenantEntity entity, List<TenantLinkModel> linkList);

    /**
     * 更新
     * @param id
     * @param entity
     * @param linkList
     * @return
     */
    boolean update(String id, TenantEntity entity, List<TenantLinkModel> linkList);

    /**
     * 创建租户库
     * @param dbName
     * @return
     */
    boolean createDb(String dbName);

    /**
     * 创建租户库关联maxkey
     * @param dbName
     * @return
     */
    boolean createDb(String dbName,String tenantId);

    /**
     * 创建字段隔离数据表
     *
     * @param dbName
     * @return
     */
    boolean createColumnDb(String dbName,String tenantId);


    /**
     * 删除
     * @param entity
     * @param deForm
     */
    void deleteColumnData(TenantEntity entity, TenantDeForm deForm);
}
