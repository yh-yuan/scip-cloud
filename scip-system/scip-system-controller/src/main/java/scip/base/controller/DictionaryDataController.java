package scip.base.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import scip.base.ActionResult;
import scip.base.DictionaryDataApi;
import scip.base.entity.DictionaryDataEntity;
import scip.base.entity.DictionaryTypeEntity;
import scip.base.model.dictionarydata.*;
import scip.base.model.dictionarytype.DictionaryTypeSelectModel;
import scip.base.model.dictionarytype.DictionaryTypeSelectVO;
import scip.base.model.util.DictionaryDataVO;
import scip.base.service.DictionaryDataService;
import scip.base.service.DictionaryTypeService;
import scip.base.vo.DownloadVO;
import scip.base.vo.ListVO;
import scip.emnus.ModuleTypeEnum;
import scip.exception.DataException;
import scip.intercept.IgnoreTenant;
import scip.util.FileUtil;
import scip.util.JsonUtil;
import scip.util.StringUtil;
import scip.util.treeutil.ListToTreeUtil;
import scip.util.treeutil.SumTree;
import scip.util.treeutil.TreeDotUtils;
import scip.util.type.StringNumber;

import javax.validation.Valid;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 字典数据
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 */
@Api(tags = "数据字典", value = "DictionaryData")
@RestController
@RequestMapping("/DictionaryData")
public class DictionaryDataController implements DictionaryDataApi {

    @Autowired
    private DictionaryDataService dictionaryDataService;
    @Autowired
    private DictionaryTypeService dictionaryTypeService;

    /**
     * 获取数据字典列表
     *
     * @return
     */
    @ApiOperation("获取数据字典列表")
    @GetMapping("/{dictionaryTypeId}")
    public ActionResult bindDictionary(@PathVariable("dictionaryTypeId") String dictionaryTypeId, PageDictionaryData pageDictionaryData) {
        List<DictionaryDataEntity> data = dictionaryDataService.getList(dictionaryTypeId);
        List<DictionaryDataEntity> dataAll = data;
        if (StringUtil.isNotEmpty(pageDictionaryData.getKeyword())) {
            data = data.stream().filter(t -> t.getFullName().contains(pageDictionaryData.getKeyword()) || t.getEnCode().contains(pageDictionaryData.getKeyword())).collect(Collectors.toList());
        }
        if (pageDictionaryData.getIsTree() != null && StringNumber.ONE.equals(pageDictionaryData.getIsTree())) {
            List<DictionaryDataEntity> treeData = JsonUtil.getJsonToList(ListToTreeUtil.treeWhere(data, dataAll), DictionaryDataEntity.class);
            List<DictionaryDataModel> voListVO = JsonUtil.getJsonToList(treeData, DictionaryDataModel.class);
            List<SumTree<DictionaryDataModel>> sumTrees = TreeDotUtils.convertListToTreeDot(voListVO);
            List<DictionaryDataListVO> list = JsonUtil.getJsonToList(sumTrees, DictionaryDataListVO.class);
            ListVO<DictionaryDataListVO> treeVo = new ListVO<>();
            treeVo.setList(list);
            return ActionResult.success(treeVo);
        }
        List<DictionaryDataModel> voListVO = JsonUtil.getJsonToList(data, DictionaryDataModel.class);
        ListVO<DictionaryDataModel> treeVo = new ListVO<>();
        treeVo.setList(voListVO);
        return ActionResult.success(treeVo);
    }


    /**
     * 获取数据字典列表
     *
     * @return
     */
    @ApiOperation("获取数据字典列表(分类+内容)")
    @GetMapping("/All")
    public ActionResult allBindDictionary() {
        List<DictionaryTypeEntity> dictionaryTypeList = dictionaryTypeService.getList();
        List<Map<String, Object>> list = new ArrayList<>();
        if(dictionaryTypeList.size() > 0) {
            Set<String> typeIds = new HashSet<>();
            for (DictionaryTypeEntity dictionaryTypeEntity : dictionaryTypeList) {
                typeIds.add(dictionaryTypeEntity.getId());
            }
            Map<String, Map<String, Boolean>> hasAddMap = new HashMap<>();
            Map<String, List<Map<String, Object>>> childNodeMap = new HashMap<>();
            List<DictionaryDataEntity> allChildNodeList = dictionaryDataService.getList(typeIds, true);
            for(DictionaryDataEntity dataEntity : allChildNodeList) {
                String templateId = dataEntity.getTemplateId();
                String typeId = dataEntity.getDictionaryTypeId();
                Map<String, Boolean> typeMap = hasAddMap.getOrDefault(typeId, new HashMap<>());
                String id = dataEntity.getId();
                Map<String, Object> ht = new HashMap<>();
                ht.put("fullName", dataEntity.getFullName());
                ht.put("enCode", dataEntity.getEnCode() == null ? "" : dataEntity.getEnCode());
                ht.put("id", id);
                ht.put("parentId", dataEntity.getParentId());
                if(typeMap.getOrDefault(id, false) == false) {
                    List<Map<String, Object>> selectList = childNodeMap.getOrDefault(typeId, new ArrayList<>());
                    selectList.add(ht);
                    childNodeMap.put(typeId, selectList);
                    typeMap.put(dataEntity.getId(), true);
                    hasAddMap.put(typeId, typeMap);
                }
                if(templateId != null && !templateId.equals(typeId)) {
                    Map<String, Boolean> templateIdMap = hasAddMap.getOrDefault(typeId, new HashMap<>());
                    if(templateIdMap.getOrDefault(id, false) == false) {
                        List<Map<String, Object>> selectList = childNodeMap.getOrDefault(templateId, new ArrayList<>());
                        selectList.add(ht);
                        childNodeMap.put(templateId, selectList);
                        templateIdMap.put(dataEntity.getId(), true);
                        hasAddMap.put(templateId, templateIdMap);
                    }
                }
            }

            for (DictionaryTypeEntity dictionaryTypeEntity : dictionaryTypeList) {
//            dictionaryTypeList.parallelStream().forEach(dictionaryTypeEntity -> {
                List<Map<String, Object>> selectList = childNodeMap.getOrDefault(dictionaryTypeEntity.getId(), new ArrayList<>());
                if (selectList.size() > 0) {
                    if (dictionaryTypeEntity.getIsTree() != null && dictionaryTypeEntity.getIsTree().compareTo(1) == 0) {
                        //==============转换树
                        List<SumTree<DictionaryDataAllModel>> list1 = TreeDotUtils.convertListToTreeDot(JsonUtil.getJsonToList(selectList, DictionaryDataAllModel.class));
                        List<DictionaryDataAllVO> list2 = JsonUtil.getJsonToList(list1, DictionaryDataAllVO.class);
                        //==============
                        Map<String, Object> ht_item = new HashMap<>();
                        ht_item.put("id", dictionaryTypeEntity.getId());
                        ht_item.put("enCode", dictionaryTypeEntity.getEnCode());
                        ht_item.put("dictionaryList", list2);
                        ht_item.put("isTree", 1);
                        list.add(ht_item);
                    } else {
                        Map<String, Object> ht_item = new HashMap<>();
                        ht_item.put("id", dictionaryTypeEntity.getId());
                        ht_item.put("enCode", dictionaryTypeEntity.getEnCode());
                        ht_item.put("dictionaryList", selectList);
                        ht_item.put("isTree", 0);
                        list.add(ht_item);
                    }
                }
//            });
            }
        }
        ListVO<Map<String, Object>> vo = new ListVO<>();
        vo.setList(list);
        return ActionResult.success(vo);
    }


    /**
     * 获取数据字典下拉框数据
     *
     * @param dictionaryTypeId 类别主键
     * @return
     */
    @ApiOperation("获取数据字典分类下拉框数据")
    @GetMapping("{dictionaryTypeId}/Selector/{id}")
    public ActionResult treeView(@PathVariable("dictionaryTypeId") String dictionaryTypeId, String isTree, @PathVariable("id") String id) {

        DictionaryTypeEntity typeEntity = dictionaryTypeService.getInfo(dictionaryTypeId);
        List<DictionaryDataModel> treeList = new ArrayList<>();
        DictionaryDataModel treeViewModel = new DictionaryDataModel();
        treeViewModel.setId("0");
        treeViewModel.setFullName(typeEntity.getFullName());
        treeViewModel.setParentId("-1");
        treeViewModel.setIcon("fa fa-tags");
        treeList.add(treeViewModel);
        if (isTree != null && StringNumber.ONE.equals(isTree)) {
            List<DictionaryDataEntity> data = dictionaryDataService.getList(dictionaryTypeId);
            //过滤子集
            if (!"0".equals(id)) {
                data.remove(dictionaryDataService.getInfo(id));
            }
            for (DictionaryDataEntity entity : data) {
                DictionaryDataModel treeModel = new DictionaryDataModel();
                treeModel.setId(entity.getId());
                treeModel.setFullName(entity.getFullName());
                treeModel.setParentId("-1".equals(entity.getParentId()) ? entity.getDictionaryTypeId() : entity.getParentId());
                treeList.add(treeModel);
            }
        }
        List<SumTree<DictionaryDataModel>> sumTrees = TreeDotUtils.convertListToTreeDotFilter(treeList);
        List<DictionaryDataSelectVO> list = JsonUtil.getJsonToList(sumTrees, DictionaryDataSelectVO.class);
        ListVO<DictionaryDataSelectVO> treeVo = new ListVO<>();
        treeVo.setList(list);
        return ActionResult.success(treeVo);
    }

    /**
     * 获取字典分类
     *
     * @return
     */
    @ApiOperation("获取某个字典数据下拉框列表")
    @GetMapping("/{dictionaryTypeId}/Data/Selector")
    public ActionResult selectorOneTreeView(@PathVariable("dictionaryTypeId") String dictionaryTypeId) {
        List<DictionaryDataEntity> data = dictionaryDataService.getList(dictionaryTypeId, true);
        if (data.isEmpty()) {
            DictionaryTypeEntity typeEntity = dictionaryTypeService.getInfoByTemplateId(dictionaryTypeId);
            if (typeEntity != null) {
                data = dictionaryDataService.getList(typeEntity.getId(), true);
            }

        }
        List<DictionaryTypeSelectModel> voListVO = JsonUtil.getJsonToList(data, DictionaryTypeSelectModel.class);
        List<SumTree<DictionaryTypeSelectModel>> sumTrees = TreeDotUtils.convertListToTreeDot(voListVO);
        List<DictionaryTypeSelectVO> list = JsonUtil.getJsonToList(sumTrees, DictionaryTypeSelectVO.class);
        ListVO<DictionaryTypeSelectVO> vo = new ListVO<>();
        vo.setList(list);
        return ActionResult.success(vo);
    }


    /**
     * 获取数据字典信息
     *
     * @param id 主键值
     * @return
     */
    @ApiOperation("获取数据字典信息")
    @GetMapping("/{id}/Info")
    public ActionResult info(@PathVariable("id") String id) throws DataException {
        DictionaryDataEntity entity = dictionaryDataService.getInfo(id);
        DictionaryDataInfoVO vo = JsonUtil.getJsonToBeanEx(entity, DictionaryDataInfoVO.class);
        return ActionResult.success(vo);
    }

    /**
     * 重复验证（名称）
     *
     * @param dictionaryTypeId 类别主键
     * @param fullName         名称
     * @param id               主键值
     * @return
     */
    @ApiOperation("（待定）重复验证（名称）")
    @GetMapping("/IsExistByFullName")
    public ActionResult isExistByFullName(String dictionaryTypeId, String fullName, String id) {
        boolean data = dictionaryDataService.isExistByFullName(dictionaryTypeId, fullName, id);
        return ActionResult.success(data);
    }

    /**
     * 重复验证（编码）
     *
     * @param dictionaryTypeId 类别主键
     * @param enCode           编码
     * @param id               主键值
     * @return
     */
    @ApiOperation("（待定）重复验证（编码）")
    @GetMapping("/IsExistByEnCode")
    public ActionResult isExistByEnCode(String dictionaryTypeId, String enCode, String id) {
        boolean data = dictionaryDataService.isExistByEnCode(dictionaryTypeId, enCode, id);
        return ActionResult.success(data);
    }


    /**
     * 添加数据字典
     *
     * @param dictionaryDataCrForm 实体对象
     * @return
     */
    @ApiOperation("添加数据字典")
    @PostMapping
    public ActionResult create(@RequestBody @Valid DictionaryDataCrForm dictionaryDataCrForm) {
        DictionaryDataEntity entity = JsonUtil.getJsonToBean(dictionaryDataCrForm, DictionaryDataEntity.class);
        if (dictionaryDataService.isExistByFullName(entity.getDictionaryTypeId(), entity.getFullName(), entity.getId())) {
            return ActionResult.fail("字典名称不能重复");
        }
        if (dictionaryDataService.isExistByEnCode(entity.getDictionaryTypeId(), entity.getEnCode(), entity.getId())) {
            return ActionResult.fail("字典编码不能重复");
        }
        dictionaryDataService.create(entity);
        return ActionResult.success("新建成功");
    }

    /**
     * 修改数据字典
     *
     * @param dictionaryDataUpForm 实体对象
     * @param id                   主键值
     * @return
     */
    @ApiOperation("修改数据字典")
    @PostMapping("/Update/{id}")
    public ActionResult update(@PathVariable("id") String id, @RequestBody @Valid DictionaryDataUpForm dictionaryDataUpForm) {
        DictionaryDataEntity entity = JsonUtil.getJsonToBean(dictionaryDataUpForm, DictionaryDataEntity.class);
        if (dictionaryDataService.isExistByFullName(entity.getDictionaryTypeId(), entity.getFullName(), id)) {
            return ActionResult.fail("字典名称不能重复");
        }
        if (dictionaryDataService.isExistByEnCode(entity.getDictionaryTypeId(), entity.getEnCode(), id)) {
            return ActionResult.fail("字典编码不能重复");
        }
        boolean flag = dictionaryDataService.update(id, entity);
        if (flag == false) {
            return ActionResult.success("更新失败，数据不存在");
        }
        return ActionResult.success("更新成功");

    }

    /**
     * 删除数据字典
     *
     * @param id 主键值
     * @return
     */
    @ApiOperation("删除数据字典")
    @GetMapping("/Delete/{id}")
    public ActionResult delete(@PathVariable("id") String id) {
        DictionaryDataEntity entity = dictionaryDataService.getInfo(id);
        if (entity != null) {
            if (dictionaryDataService.isExistSubset(entity.getId())) {
                return ActionResult.fail("字典类型下面有字典值禁止删除");
            }
            dictionaryDataService.delete(entity);
            return ActionResult.success("删除成功");
        }
        return ActionResult.fail("删除失败，数据不存在");
    }

    /**
     * 更新字典状态
     *
     * @param id 主键值
     * @return
     */
    @ApiOperation("更新字典状态")
    @PostMapping("/{id}/Actions/State")
    public ActionResult update(@PathVariable("id") String id) {
        DictionaryDataEntity entity = dictionaryDataService.getInfo(id);
        if (entity != null) {
            if (entity.getEnabledMark() == 1) {
                entity.setEnabledMark(0);
            } else {
                entity.setEnabledMark(1);
            }
            boolean flag = dictionaryDataService.update(entity.getId(), entity);
            if (flag == false) {
                return ActionResult.success("更新失败，数据不存在");
            }
        }
        return ActionResult.success("更新成功");
    }

    /**
     * 数据字典导出功能
     *
     * @param id 接口id
     */
    @ApiOperation("导出数据字典数据")
    @GetMapping("/{id}/Action/Export")
    public ActionResult exportFile(@PathVariable("id") String id) {
        DownloadVO downloadVO = dictionaryDataService.exportData(id);
        return ActionResult.success(downloadVO);
    }

    /**
     * 数据字典导入功能
     *
     * @param multipartFile
     * @return
     * @throws DataException
     */
    @ApiOperation("数据字典导入功能")
    @PostMapping(value = "/Action/Import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ActionResult importFile(@RequestPart("file") MultipartFile multipartFile) throws DataException {
        //判断是否为.json结尾
        if (FileUtil.existsSuffix(multipartFile, ModuleTypeEnum.SYSTEM_DICTIONARYDATA.getTableName())) {
            return ActionResult.fail("导入文件格式错误");
        }
        //获取文件内容
        String fileContent = FileUtil.getFileContent(multipartFile);
        try {
            DictionaryExportModel exportModel = JsonUtil.getJsonToBean(fileContent, DictionaryExportModel.class);
            List<DictionaryTypeEntity> list = exportModel.getList();
            //父级分类id不存在的话，直接抛出异常
            //如果分类只有一个
            if (list.size() == 1 && !"-1".equals(list.get(0).getParentId()) && dictionaryTypeService.getInfo(list.get(0).getParentId()) == null) {
                return ActionResult.fail("导入失败，查询不到上级分类");
            }
            //如果有多个需要验证分类是否存在
            if (list.stream().filter(t -> "-1".equals(t.getParentId())).count() < 1) {
                boolean exist = false;
                for (DictionaryTypeEntity dictionaryTypeEntity : list) {
                    //判断父级是否存在
                    if (dictionaryTypeService.getInfo(dictionaryTypeEntity.getParentId()) != null) {
                        exist = true;
                    }
                }
                if (!exist) {
                    return ActionResult.fail("导入失败，查询不到上级分类");
                }
            }
            //判断数据是否存在
            boolean isExists = dictionaryDataService.importData(exportModel);
            if (isExists) {
                return ActionResult.fail("数据已存在");
            }
        } catch (Exception e) {
            throw new DataException("导入失败，数据有误");
        }
        return ActionResult.success("导入成功");
    }


    /**
     * 获取字典数据信息列表
     */
    @Override
    @GetMapping("/getList/{dictionary}")
    public List<DictionaryDataEntity> getList(@PathVariable("dictionary") String dictionary) {
        return dictionaryDataService.getList(dictionary);
    }

    /**
     * 获取数据字典信息
     *
     * @param id 主键值
     * @return
     */
    @Override
    @GetMapping("/getInfo/{id}")
    public DictionaryDataEntity getInfo(@PathVariable("id") String id) {
        return dictionaryDataService.getInfo(id);
    }

    /**
     * 获取数据字典信息
     *
     * @param id       主键值
     * @param tenantId 租户id
     * @return
     */
    @Override
    @GetMapping("/getInfo/{id}/{tenantId}")
    @IgnoreTenant
    public DictionaryDataEntity getInfo(@PathVariable("id") String id, @PathVariable("tenantId") String tenantId) {
        return dictionaryDataService.getInfoForTenant(id, tenantId);
    }

    /**
     * 获取字典数据信息列表
     *
     * @param typeCode 字典分类code
     * @param dataCode 字典数据code
     * @return
     * @throws DataException
     */
    @Override
    @GetMapping("/getByTypeDataCode")
    public ActionResult<DictionaryDataEntity> getByTypeDataCode(@RequestParam("typeCode") String typeCode, @RequestParam("dataCode") String dataCode) throws DataException {
        DictionaryDataEntity entity = dictionaryDataService.getByTypeDataCode(typeCode, dataCode);
        return ActionResult.success(entity);
    }

    @Override
    @GetMapping("/getDicList/{dictionaryTypeId}")
    public List<DictionaryDataEntity> getDicList(@PathVariable("dictionaryTypeId") String dictionaryTypeId) {
        return dictionaryDataService.getDicList(dictionaryTypeId);
    }

    @Override
    @GetMapping("/getDicList/{dictionaryTypeId}/{enable}")
    public List<DictionaryDataEntity> getList(@PathVariable("dictionaryTypeId") String dictionaryTypeId, @PathVariable("enable") String enable) {
        if ("true".equals(enable)) {
            return dictionaryDataService.getList(dictionaryTypeId, true);
        }
        return dictionaryDataService.getList(dictionaryTypeId, false);
    }

    /**
     * 获取字典数据信息列表
     *
     * @param typeCode 字典分类code
     * @return
     */
    @Override
    @GetMapping("/getListByTypeDataCode/{typeCode}")
    public ActionResult<List<DictionaryDataEntity>> getListByTypeDataCode(@PathVariable("typeCode") String typeCode) {
        DictionaryTypeEntity dictionaryTypeEntity = dictionaryTypeService.getInfoByEnCode(typeCode);
        List<DictionaryDataEntity> list = null;
        if (dictionaryTypeEntity != null) {
            list = dictionaryDataService.getList(dictionaryTypeEntity.getId());
        }
        return ActionResult.success(list);
    }

    @Override
    @PostMapping("/getDicList")
    public List<DictionaryDataEntity> getDictionName(@RequestBody List<String> id) {
        return dictionaryDataService.getDictionName(id);
    }

    @Override
    @GetMapping("/getSwapInfo/{value}/{parentId}")
    public DictionaryDataEntity getSwapInfo(@PathVariable("value") String value, @PathVariable("parentId") String parentId) {
        return dictionaryDataService.getSwapInfo(value, parentId);
    }

    /**
     * 获取字典数据信息列表
     *
     * @param dictionaryTypeId 字典分类code
     * @param tenantId         租户id
     * @return
     */
    @Override
    @IgnoreTenant
    public List<DictionaryDataEntity> getListByTypeDataCodeForTenant(String dictionaryTypeId, String tenantId) {
        DictionaryTypeEntity dictionaryTypeEntity = dictionaryTypeService.getInfoByEnCodeForTenant(dictionaryTypeId, tenantId);
        List<DictionaryDataEntity> list = null;
        if (dictionaryTypeEntity != null) {
            list = dictionaryDataService.getListForTenant(dictionaryTypeEntity.getId(), tenantId);
        }
        return list;
    }

    /**
     * 获取数据字典列表
     *
     * @param tenantId
     * @return
     */
    @Override
    @GetMapping("/allBindDictionary")
    @IgnoreTenant
    public ListVO<Map<String, Object>> allBindDictionary(String tenantId) {
        List<DictionaryTypeEntity> dictionaryTypeList = dictionaryTypeService.getList(tenantId);
        List<Map<String, Object>> list = new ArrayList<>();
        for (DictionaryTypeEntity dictionaryTypeEntity : dictionaryTypeList) {
            List<DictionaryDataEntity> childNodeList = dictionaryDataService.getList(dictionaryTypeEntity.getId(), true, tenantId);
            if (dictionaryTypeEntity.getIsTree() != null && dictionaryTypeEntity.getIsTree().compareTo(1) == 0) {
                List<Map<String, Object>> selectList = new ArrayList<>();
                for (DictionaryDataEntity item : childNodeList) {
                    Map<String, Object> ht = new HashMap<>();
                    ht.put("fullName", item.getFullName());
                    ht.put("enCode", item.getEnCode() == null ? "" : item.getEnCode());
                    ht.put("id", item.getId());
                    ht.put("parentId", item.getParentId());
                    selectList.add(ht);
                }
                //==============转换树
                List<SumTree<DictionaryDataAllModel>> list1 = TreeDotUtils.convertListToTreeDot(JsonUtil.getJsonToList(selectList, DictionaryDataAllModel.class));
                List<DictionaryDataAllVO> list2 = JsonUtil.getJsonToList(list1, DictionaryDataAllVO.class);
                //==============
                Map<String, Object> ht_item = new HashMap<>();
                ht_item.put("id", dictionaryTypeEntity.getId());
                ht_item.put("enCode", dictionaryTypeEntity.getEnCode());
                ht_item.put("dictionaryList", list2);
                ht_item.put("isTree", 1);
                list.add(ht_item);
            } else {
                List<Map<String, Object>> selectList = new ArrayList<>();
                for (DictionaryDataEntity item : childNodeList) {
                    Map<String, Object> ht = new HashMap<>();
                    ht.put("enCode", item.getEnCode());
                    ht.put("id", item.getId());
                    ht.put("fullName", item.getFullName());
                    selectList.add(ht);
                }
                Map<String, Object> ht_item = new HashMap<>();
                ht_item.put("id", dictionaryTypeEntity.getId());
                ht_item.put("enCode", dictionaryTypeEntity.getEnCode());
                ht_item.put("dictionaryList", selectList);
                ht_item.put("isTree", 0);
                list.add(ht_item);
            }
        }
        ListVO<Map<String, Object>> vo = new ListVO<>();
        vo.setList(list);
        return vo;
    }

    @Override
    @PostMapping("/selectInfoByIds")
    @ResponseBody
    public List<DictionaryDataEntity> selectInfoByIds(@RequestBody DictionaryDataVO dictionaryDataVO) {
        List<DictionaryDataEntity> dictionaryDataEntities = dictionaryDataService.selectInfoByIds(dictionaryDataVO.getIds());
        return dictionaryDataEntities;
    }

    @Override
    @GetMapping("/selectByDicCode/{typeCode}/{dataCode}")
    @ResponseBody
    public DictionaryDataEntity selectByDicCode(@PathVariable("typeCode") String typeCode, @PathVariable("dataCode") String dataCode) {
        DictionaryDataEntity result = new DictionaryDataEntity();
        LambdaQueryWrapper<DictionaryTypeEntity> queryType = new LambdaQueryWrapper<>();
        queryType.eq(DictionaryTypeEntity::getEnCode, typeCode);
        List<DictionaryTypeEntity> typeList = dictionaryTypeService.list(queryType);
        if (typeList.size() > 0) {
            LambdaQueryWrapper<DictionaryDataEntity> queryData = new LambdaQueryWrapper<>();
            queryData.eq(DictionaryDataEntity::getDictionaryTypeId, typeList.get(0).getId());
            queryData.eq(DictionaryDataEntity::getEnCode, dataCode);
            queryData.eq(DictionaryDataEntity::getEnabledMark, 1);
            List<DictionaryDataEntity> dataList = dictionaryDataService.list(queryData);
            if (dataList.size() > 0) {
                return dataList.get(0);
            }
        }
        return result;
    }

    /**
     * 根据字典类型编码获取字典数据列表
     *
     * @param typeCode 字典类型编码
     * @return
     */
    @Override
    @GetMapping("/selectByDicCode/{typeCode}")
    @ResponseBody
    public List<DictionaryDataEntity> selectByTypeCode(@PathVariable("typeCode") String typeCode) {
        List<DictionaryDataEntity> result = new ArrayList<>();
        LambdaQueryWrapper<DictionaryTypeEntity> queryType = new LambdaQueryWrapper<>();
        queryType.eq(DictionaryTypeEntity::getEnCode, typeCode);
        List<DictionaryTypeEntity> typeList = dictionaryTypeService.list(queryType);
        if (typeList != null && !typeList.isEmpty()) {
            LambdaQueryWrapper<DictionaryDataEntity> queryData = new LambdaQueryWrapper<>();
            queryData.eq(DictionaryDataEntity::getDictionaryTypeId, typeList.get(0).getId());
            queryData.eq(DictionaryDataEntity::getEnabledMark, 1);
            result = dictionaryDataService.list(queryData);

        }
        return result;
    }

}
