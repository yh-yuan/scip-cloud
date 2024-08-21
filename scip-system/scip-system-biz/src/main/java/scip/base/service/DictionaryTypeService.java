package scip.base.service;


import com.baomidou.mybatisplus.extension.service.IService;
import scip.base.entity.DictionaryDataEntity;
import scip.base.entity.DictionaryTypeEntity;

import java.util.List;

/**
 * 字典分类
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
public interface DictionaryTypeService extends IService<DictionaryTypeEntity> {

    /**
     * 列表
     *
     * @return
     */
    List<DictionaryTypeEntity> getList();

    /**
     * 列表
     * @param tenantId 租户id
     * @return
     */
    List<DictionaryTypeEntity> getList(String tenantId);

    /**
     * 全部列表
     *
     * @return
     */
    List<DictionaryTypeEntity> getAllList();

    /**
     * 信息
     *
     * @param enCode 代码
     * @return
     */
    DictionaryTypeEntity getInfoByEnCode(String enCode);

    /**
     * 信息
     *
     * @param id 主键值
     * @return
     */
    DictionaryTypeEntity getInfo(String id);

    /**
     * 验证名称
     *
     * @param fullName 名称
     * @param id       主键值
     * @return
     */
    boolean isExistByFullName(String fullName, String id);

    /**
     * 验证编码
     *
     * @param enCode 编码
     * @param id     主键值
     * @return
     */
    boolean isExistByEnCode(String enCode, String id);

    /**
     * 创建
     *
     * @param entity 实体对象
     */
    void create(DictionaryTypeEntity entity);

    /**
     * 更新
     *
     * @param id     主键值
     * @param entity 实体对象
     * @return
     */
    boolean update(String id, DictionaryTypeEntity entity);

    /**
     * 删除
     *
     * @param entity 实体对象
     * @return
     */
    boolean delete(DictionaryTypeEntity entity);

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

    DictionaryTypeEntity getInfoByEnCodeForTenant(String dictionaryTypeId, String tenantId);

    List<DictionaryTypeEntity> selectByCodes(List<String> codes);

    DictionaryTypeEntity getInfoByTemplateId(String dictionaryTypeId);
}
