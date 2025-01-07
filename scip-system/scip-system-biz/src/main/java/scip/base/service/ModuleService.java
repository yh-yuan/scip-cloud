package scip.base.service;


import com.baomidou.mybatisplus.extension.service.IService;
import scip.base.entity.ModuleEntity;
import scip.base.model.module.ModuleExportModel;
import scip.base.vo.DownloadVO;
import scip.exception.DataException;

import java.util.List;

/**
 * 系统功能
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
public interface ModuleService extends IService<ModuleEntity> {

    /**
     * 列表
     * @return
     */
    List<ModuleEntity> getList();

    /**
     * 列表
     * @return
     */
    List<ModuleEntity> getListByTenantId(String tenantId);


    /**
     * 列表
     *
     * @param systemId 系统id
     * @param category
     * @param keyword
     * @param parentId
     * @return ignore
     */
    List<ModuleEntity> getList(String systemId, String category, String keyword, String type, String enabledMark, String parentId);

    /**
     * 通过id获取子菜单
     *
     * @param id
     * @return
     */
    List<ModuleEntity> getList(String id);

    /**
     * 信息
     *
     * @param id 主键值
     * @return ignore
     */
    ModuleEntity getInfo(String id);

    /**
     * 信息
     *
     * @param id 主键值
     * @return
     */
    ModuleEntity getInfo(String id, String systemId);

    /**
     * 验证编码
     *
     * @param entity   实体
     * @param category 分类
     * @param systemId 分类
     * @return ignore
     */
    boolean isExistByFullName(ModuleEntity entity, String category, String systemId);

    /**
     * 信息
     *
     * @param fullName 主键值
     * @return ignore
     */
    List<ModuleEntity> getInfoByFullName(String fullName, String systemId);

    /**
     * 信息
     *
     * @param templateId tenantId
     * @return ignore
     */
    List<ModuleEntity> getListByTemplateId(String templateId, String tenantId);

    /**
     * 验证编码
     *
     * @param entity   实体
     * @param category 分类
     * @param systemId 分类
     * @return ignore
     */
    boolean isExistByEnCode(ModuleEntity entity, String category, String systemId);

    /**
     * 删除
     *
     * @param entity 实体对象
     */
    void delete(ModuleEntity entity);

    /**
     * 创建
     *
     * @param entity 实体对象
     */
    void create(ModuleEntity entity);

    /**
     * 更新
     *
     * @param id     主键值
     * @param entity 实体对象
     * @return
     */
    boolean update(String id, ModuleEntity entity);

    /**
     * 导出数据
     *
     * @param id
     * @return DownloadVO
     */
    DownloadVO exportData(String id);

    /**
     * 导入数据
     *
     * @param exportModel
     * @return
     */
    boolean importData(ModuleExportModel exportModel) throws DataException;

    /**
     * 功能设计发布功能自动创建app pc菜单
     * @return
     */
    List<ModuleEntity> getModuleList(String visualId);

    /**
     * 删除
     *
     * @param systemId 实体对象
     */
    void deleteBySystemId(String systemId);

    List<ModuleEntity> getModuleByIdList(List<String> objectIdList);
}
