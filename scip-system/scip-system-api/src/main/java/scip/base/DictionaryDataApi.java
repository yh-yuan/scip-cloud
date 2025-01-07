package scip.base;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import scip.base.entity.DictionaryDataEntity;
import scip.base.fallback.DictionaryDataApiFallback;
import scip.base.model.util.DictionaryDataVO;
import scip.base.vo.ListVO;
import scip.exception.DataException;
import scip.utils.FeignName;

import java.util.List;
import java.util.Map;

/**
 * 调用数据字典Api
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 */
@FeignClient(name = FeignName.SYSTEM_SERVER_NAME, fallback = DictionaryDataApiFallback.class, path = "/DictionaryData")
public interface DictionaryDataApi {
    /**
     * 获取字典数据信息列表
     *
     * @param dictionary
     * @return
     */
    @GetMapping("/getList/{dictionary}")
    List<DictionaryDataEntity> getList(@PathVariable("dictionary") String dictionary);

    /**
     * 获取字典数据信息
     *
     * @param id
     * @return
     */
    @GetMapping("/getInfo/{id}")
    DictionaryDataEntity getInfo(@PathVariable("id") String id);

    /**
     * 获取字典数据信息
     *
     * @param id
     * @param tenantId
     * @return
     */
    @GetMapping("/getInfo/{id}/{tenantId}")
    DictionaryDataEntity getInfo(@PathVariable("id") String id, @PathVariable("tenantId") String tenantId);

    /**
     * 获取字典数据信息列表
     *
     * @param typeCode 字典分类code
     * @return
     */
    @GetMapping("/getListByTypeDataCode/{typeCode}")
    ActionResult<List<DictionaryDataEntity>> getListByTypeDataCode(@PathVariable("typeCode") String typeCode);

    /**
     * 获取字典数据信息列表
     *
     * @param typeCode 字典分类code
     * @param dataCode 字典数据code
     * @return
     * @throws DataException
     */
    @GetMapping("/getByTypeDataCode")
    ActionResult<DictionaryDataEntity> getByTypeDataCode(@RequestParam("typeCode") String typeCode, @RequestParam("dataCode") String dataCode) throws DataException;

    /**
     * 通过数据字典id获取数据字典信息
     *
     * @param dictionaryTypeId
     * @return
     */
    @GetMapping("/getDicList/{dictionaryTypeId}")
    List<DictionaryDataEntity> getDicList(@PathVariable("dictionaryTypeId") String dictionaryTypeId);

    /**
     * 通过数据分类id获取id，可选择是否获取有效的数据
     *
     * @param dictionaryTypeId
     * @param enable
     * @return
     */
    @GetMapping("/getDicList/{dictionaryTypeId}/{enable}")
    List<DictionaryDataEntity> getList(@PathVariable("dictionaryTypeId") String dictionaryTypeId, @PathVariable("enable") String enable);


    /**
     * 通过数据字典id获取数据字典信息
     *
     * @return
     */
    @PostMapping("/getDicList")
    List<DictionaryDataEntity> getDictionName(@RequestBody List<String> id);

    /**
     * 代码生成器 数据字典转换
     *
     * @param value
     * @param value
     * @return
     */
    @GetMapping("/getSwapInfo/{value}/{parentId}")
    DictionaryDataEntity getSwapInfo(@PathVariable("value") String value, @PathVariable("parentId") String parentId);

    /**
     * @param dictionaryTypeId
     * @param tenantId
     * @return
     */
    @GetMapping("/getListByTypeDataCodeForTenant")
    List<DictionaryDataEntity> getListByTypeDataCodeForTenant(@RequestParam("dictionaryTypeId") String dictionaryTypeId, @RequestParam("tenantId") String tenantId);


    /**
     * 获取数据字典列表
     *
     * @param tenantId
     * @return
     */
    @GetMapping("/allBindDictionary")
    ListVO<Map<String, Object>> allBindDictionary(@RequestParam("tenantId") String tenantId);


    /**
     * 通过数据字典id获取数据字典信息
     *
     * @return
     */
    @PostMapping("/selectInfoByIds")
    @ResponseBody
    List<DictionaryDataEntity> selectInfoByIds(@RequestBody DictionaryDataVO dictionaryDataVO);

    /**
     * 通过数据字典code获取数据字典信息
     *
     * @return
     */
    @GetMapping("/selectByDicCode/{typeCode}/{dataCode}")
    @ResponseBody
    DictionaryDataEntity selectByDicCode(@PathVariable("typeCode") String typeCode, @PathVariable("dataCode") String dataCode);

    @GetMapping("/selectByDicCode/{typeCode}")
    @ResponseBody
    List<DictionaryDataEntity> selectByTypeCode(@PathVariable("typeCode") String typeCode);
}
