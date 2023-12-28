package scip.base.service;


import com.baomidou.mybatisplus.extension.service.IService;
import scip.base.Pagination;
import scip.base.entity.ModuleButtonEntity;
import scip.base.entity.ModuleColumnEntity;

import java.util.List;

/**
 * 列表权限
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */

public interface ModuleColumnService extends IService<ModuleColumnEntity> {

    /**
     * 列表
     *
     * @return
     */
    List<ModuleColumnEntity> getList();

    /**
     * 列表
     *
     * @return ignore
     */
    List<ModuleColumnEntity> getEnabledMarkList(String enabledMark);


    /**
     * 列表
     *
     * @param moduleId 功能主键
     * @return
     */
    List<ModuleColumnEntity> getList(String moduleId);

    /**
     * 列表
     *
     * @param moduleId 功能主键
     * @param pagination
     * @return
     */
    List<ModuleColumnEntity> getList(String moduleId, Pagination pagination);

    /**
     * 列表
     * @param bindTable 绑定表格Id
     * @return
     */
    List<ModuleColumnEntity> getListByBindTable(String bindTable);

    /**
     * 信息
     *
     * @param id 主键值
     * @return
     */
    ModuleColumnEntity getInfo(String id);

    /**
     * 信息
     *
     * @param id 主键值
     * @param moduleId
     * @return ignore
     */
    ModuleColumnEntity getInfo(String id, String moduleId);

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
    void create(ModuleColumnEntity entity);

    /**
     * 创建
     * @param entitys 实体对象
     */
    void create(List<ModuleColumnEntity> entitys);

    /**
     * 更新
     *
     * @param id     主键值
     * @param entity 实体对象
     */
    boolean update(String id, ModuleColumnEntity entity);

    /**
     * 删除
     *
     * @param entity 实体对象
     */
    void delete(ModuleColumnEntity entity);

    /**
     * 上移
     *
     * @param id 主键值
     * @return
     */
    boolean first(String id);

    /**
     * 下移
     *
     * @param id 主键值
     * @return
     */
    boolean next(String id);
}
