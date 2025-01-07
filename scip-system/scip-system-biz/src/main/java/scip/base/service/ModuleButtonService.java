package scip.base.service;


import com.baomidou.mybatisplus.extension.service.IService;
import scip.base.Pagination;
import scip.base.entity.ModuleButtonEntity;

import java.util.List;

/**
 * 按钮权限
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
public interface ModuleButtonService extends IService<ModuleButtonEntity> {

    /**
     * 列表
     * @return
     */
    List<ModuleButtonEntity> getList();

    /**
     * 列表
     * @return
     */
    List<ModuleButtonEntity> getListByTenantId(String tenantId);

    /**
     * 列表
     *
     * @return ignore
     */
    List<ModuleButtonEntity> getEnabledMarkList(String enabledMark);

    /**
     * 列表
     *
     * @param moduleId 功能主键
     * @return
     */
    List<ModuleButtonEntity> getList(String moduleId);

    /**
     * 列表(带关键字的)
     *
     * @param moduleId 功能主键
     * @param pagination
     * @return
     */
    List<ModuleButtonEntity> getList(String moduleId, Pagination pagination);

    /**
     * 信息
     *
     * @param id 主键值
     * @return
     */
    ModuleButtonEntity getInfo(String id);

    /**
     * 信息
     *
     * @param id 主键值
     * @param moduleId
     * @return ignore
     */
    ModuleButtonEntity getInfo(String id, String moduleId);

    /**
     * 验证名称
     *
     * @param moduleId 功能主键
     * @param fullName 名称
     * @param id       主键值
     * @return
     */
    boolean isExistByFullName(String moduleId, String fullName, String id);

    /**
     * 验证编码
     *
     * @param moduleId 功能主键
     * @param enCode   编码
     * @param id       主键值
     * @return
     */
    boolean isExistByEnCode(String moduleId, String enCode, String id);

    /**
     * 创建
     *
     * @param entity 实体对象
     */
    void create(ModuleButtonEntity entity);

    /**
     * 更新
     *
     * @param id     主键值
     * @param entity 实体对象
     * @return
     */
    boolean update(String id, ModuleButtonEntity entity);

    /**
     * 删除
     *
     * @param entity 实体对象
     */
    void delete(ModuleButtonEntity entity);
}
