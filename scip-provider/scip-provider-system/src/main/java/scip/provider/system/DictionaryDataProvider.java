package scip.provider.system;

import scip.base.entity.DictionaryDataEntity;

import java.util.List;

/**
 * 数据字典服务提供
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
public interface DictionaryDataProvider {

    /**
     * 列表
     *
     * @return
     */
    List<DictionaryDataEntity> getList();

    /**
     * 列表
     *
     * @param dictionaryTypeId 类别主键
     * @return
     */
    List<DictionaryDataEntity> getList(String dictionaryTypeId);

    /**
     * 获取名称
     * @param id
     * @return
     */
    List<DictionaryDataEntity> getDictionName(List<String> id);
}
