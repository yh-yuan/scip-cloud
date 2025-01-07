package scip.base.service;


import com.baomidou.mybatisplus.extension.service.IService;
import scip.base.entity.ModuleDataAuthorizeSchemeEntity;

import java.util.List;

/**
 * 数据权限方案
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
public interface ModuleDataAuthorizeSchemeService extends IService<ModuleDataAuthorizeSchemeEntity> {

    /**
     * 列表
     *
     * @return
     */
    List<ModuleDataAuthorizeSchemeEntity> getList();

    /**
     * 列表
     *
     * @return ignore
     */
    List<ModuleDataAuthorizeSchemeEntity> getEnabledMarkList(String enabledMark);

    /**
     * 列表
     *
     * @param moduleId 功能主键
     * @return
     */
    List<ModuleDataAuthorizeSchemeEntity> getList(String moduleId);

    /**
     * 信息
     *
     * @param id 主键值
     * @return
     */
    ModuleDataAuthorizeSchemeEntity getInfo(String id);

    /**
     * 创建
     *
     * @param entity 实体对象
     */
    void create(ModuleDataAuthorizeSchemeEntity entity);

    /**
     * 更新
     *
     * @param id     主键值
     * @param entity 实体对象
     * @return
     */
    boolean update(String id, ModuleDataAuthorizeSchemeEntity entity);

    /**
     * 删除
     *
     * @param entity 实体对象
     */
    void delete(ModuleDataAuthorizeSchemeEntity entity);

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

    /**
     * 判断名称是否重复
     * @param id
     * @param enCode
     * @return
     */
    Boolean isExistByEnCode(String id, String enCode, String moduleId);

    /**
     * 判断名称是否重复
     * @param id
     * @param fullName
     * @return
     */
    Boolean isExistByFullName(String id, String fullName, String moduleId);

    /**
     * 是否存在全部数据
     * @param moduleId
     * @return
     */
    Boolean isExistAllData(String moduleId);

    /**
     * 临时解决移动端数据权限bug
     * @param moduleId
     * @return
     */
    String getMenuIdForApp(String moduleId);
}
