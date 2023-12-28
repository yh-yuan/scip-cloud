package scip.base.model.dictionarydata;

import scip.base.entity.DictionaryTypeEntity;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 数据字典导入导出模板
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class DictionaryExportModel implements Serializable {
    /**
     * 字典分类
     */
    private List<DictionaryTypeEntity> list;

    private String parentId;

    /**
     * 数据集合
     */
    private List<DictionaryDataExportModel> modelList;

}
