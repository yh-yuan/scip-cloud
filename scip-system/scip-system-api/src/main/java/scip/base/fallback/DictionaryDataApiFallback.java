package scip.base.fallback;

import scip.base.DictionaryDataApi;
import scip.base.ActionResult;
import scip.base.entity.DictionaryDataEntity;
import scip.base.model.util.DictionaryDataVO;
import scip.base.vo.ListVO;
import scip.exception.DataException;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 调用数据字典Api降级处理
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Component
public class DictionaryDataApiFallback implements DictionaryDataApi {
    @Override
    public List<DictionaryDataEntity> getList(String dictionary) {
        return new ArrayList<>();
    }

    @Override
    public DictionaryDataEntity getInfo(String id) {
        return null;
    }

    @Override
    public DictionaryDataEntity getInfo(String id, String tenantId) {
        return null;
    }

    @Override
    public ActionResult getListByTypeDataCode(String typeCode) {
        return null;
    }

    @Override
    public ActionResult<DictionaryDataEntity> getByTypeDataCode(String typeCode, String dataCode) throws DataException {
        return null;
    }

    @Override
    public List<DictionaryDataEntity> getDicList(String dictionaryTypeId) {
        return new ArrayList<>();
    }

    @Override
    public List<DictionaryDataEntity> getList(String dictionaryTypeId, String enable) {
        return new ArrayList<>();
    }

    @Override
    public List<DictionaryDataEntity> getDictionName(List<String> id) {
        return new ArrayList<>();
    }

    @Override
    public DictionaryDataEntity getSwapInfo(String value, String parentId) {
        return null;
    }

    @Override
    public List<DictionaryDataEntity> getListByTypeDataCodeForTenant(String dictionaryTypeId, String tenantId) {
        return new ArrayList<>();
    }

    @Override
    public ListVO<Map<String, Object>> allBindDictionary(String tenantId) {
        return new ListVO<>();
    }

    @Override
    public List<DictionaryDataEntity> selectInfoByIds(DictionaryDataVO dictionaryDataVO) {
        return new ArrayList<>();
    }

    @Override
    public DictionaryDataEntity selectByDicCode(String typeCode, String dataCode) {
        return null;
    }

    @Override
    public List<DictionaryDataEntity> selectByTypeCode(String typeCode) {
        return Collections.emptyList();
    }
}
