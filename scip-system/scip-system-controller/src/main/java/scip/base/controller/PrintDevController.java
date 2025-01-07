package scip.base.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import scip.base.ActionResult;
import scip.base.entity.DictionaryDataEntity;
import scip.base.entity.DictionaryTypeEntity;
import scip.base.entity.OperatorRecordEntity;
import scip.base.entity.PrintDevEntity;
import scip.base.model.printdev.PaginationPrint;
import scip.base.model.printdev.PrintTableTreeModel;
import scip.base.model.printdev.dto.PrintDevFormDTO;
import scip.base.model.printdev.query.PrintDevDataQuery;
import scip.base.model.printdev.query.PrintDevFieldsQuery;
import scip.base.model.printdev.vo.PrintDevListVO;
import scip.base.model.printdev.vo.PrintDevVO;
import scip.base.service.DictionaryDataService;
import scip.base.service.DictionaryTypeService;
import scip.base.service.IPrintDevService;
import scip.base.vo.DownloadVO;
import scip.base.vo.ListVO;
import scip.base.vo.PageListVO;
import scip.base.vo.PaginationVO;
import scip.constant.MsgCode;
import scip.constant.FileTypeConstant;
import scip.emnus.ModuleTypeEnum;
import scip.exception.DataException;
import scip.file.FileApi;
import scip.model.ExportModel;
import scip.permission.UserApi;
import scip.permission.entity.UserEntity;
import scip.util.*;
import scip.util.treeutil.SumTree;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 打印模板-控制器
 *
 * @author scip YY
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Api(tags = "打印模板", value = "print")
@RestController
@RequestMapping("/printDev")
public class PrintDevController {

    @Autowired
    private IPrintDevService iPrintDevService;
    @Autowired
    private FileApi fileApi;
    @Autowired
    private UserProvider userProvider;
    @Autowired
    private DictionaryDataService dictionaryDataService;
    @Autowired
    private DictionaryTypeService dictionaryTypeService;
    @Autowired
    private UserApi userApi;

    /*============增删改==============*/

    /**
     * 新增打印模板对象
     *
     * @param printDevForm 打印模板数据传输对象
     * @return 执行结果标识
     */
    @ApiOperation("新增")
    @PostMapping
    public ActionResult<PrintDevFormDTO> create(@RequestBody @Valid PrintDevFormDTO printDevForm) {
        PrintDevEntity printDevEntity = JsonUtil.getJsonToBean(printDevForm, PrintDevEntity.class);
        // 校验
        try{
            iPrintDevService.creUpdateCheck(printDevEntity, true, true);
        }catch (Exception e){
            return ActionResult.fail(e.getMessage());
        }
        printDevEntity.setId(RandomUtil.uuId());
        iPrintDevService.save(printDevEntity);
        return ActionResult.success(MsgCode.SU001.get());
    }

    /**
     * 删除打印模板
     *
     * @param id           打印模板id
     * @param printDevForm 打印模板数据传输对象
     * @return 执行结果标识
     */
    @ApiOperation("编辑")
    @PostMapping("/Update/{id}")
    public ActionResult<PrintDevFormDTO> update(@PathVariable String id, @RequestBody @Valid PrintDevFormDTO printDevForm) {
        PrintDevEntity printDevEntity = JsonUtil.getJsonToBean(printDevForm, PrintDevEntity.class);
        PrintDevEntity originEntity = iPrintDevService.getById(id);
        try{
            iPrintDevService.creUpdateCheck(printDevEntity,
                    !originEntity.getFullName().equals(printDevForm.getFullName()),
                    !originEntity.getEnCode().equals(printDevForm.getEnCode()));
        }catch (Exception e){
            return ActionResult.fail(e.getMessage());
        }
        printDevEntity.setId(id);
        iPrintDevService.updateById(printDevEntity);
        return ActionResult.success(MsgCode.SU004.get());
    }

    /**
     * 复制打印模板
     *
     * @param id 打印模板id
     * @return 执行结果标识
     */
    @ApiOperation("复制")
    @PostMapping("/{id}/Actions/Copy")
    public ActionResult<PageListVO<PrintDevEntity>> copy(@PathVariable String id) {
        int randomNum = (int)(Math.random() * 100000);
        PrintDevEntity entity = iPrintDevService.getById(id);
        entity.setFullName(entity.getFullName() + ".副本" + randomNum);
        if(entity.getFullName().length() > 50){
            return ActionResult.fail(MsgCode.PRI006.get());
        }
        entity.setEnCode(entity.getEnCode() + "." + randomNum);
        entity.setId(RandomUtil.uuId());
        entity.setEnabledMark(0);
        entity.setLastModifyTime(null);
        entity.setLastModifyUserId(null);
        entity.setId(RandomUtil.uuId());
        PrintDevEntity entityBean = JsonUtil.getJsonToBean(entity, PrintDevEntity.class);
        iPrintDevService.save(entityBean);
        return ActionResult.success(MsgCode.SU007.get());
    }

    /**
     * 删除打印模板
     *
     * @param id 打印模板id
     * @return ignore
     */
    @ApiOperation("删除")
    @GetMapping("/Delete/{id}")
    public ActionResult<PrintDevFormDTO> delete(@PathVariable String id) {
        //对象存在判断
        if (iPrintDevService.getById(id) != null) {
            iPrintDevService.removeById(id);
            return ActionResult.success(MsgCode.SU003.get());
        } else {
            return ActionResult.fail(MsgCode.FA003.get());
        }
    }

    /**
     * 修改打印模板可用状态
     *
     * @param id 打印模板id
     * @return 执行结果标识
     */
    @ApiOperation("修改状态")
    @PostMapping("/{id}/Actions/State")
    public ActionResult<PageListVO<PrintDevEntity>> state(@PathVariable String id) {
        PrintDevEntity entity = iPrintDevService.getById(id);
        if (entity != null) {
            if ("1".equals(entity.getEnabledMark().toString())) {
                entity.setEnabledMark(0);
            } else {
                entity.setEnabledMark(1);
            }
            iPrintDevService.updateById(entity);
            return ActionResult.success(MsgCode.SU004.get());
        }
        return ActionResult.fail(MsgCode.FA002.get());
    }

    /*============查询==============*/

    /**
     * 查看单个模板详情
     *
     * @param id 打印模板id
     * @return 单个模板对象
     */
    @ApiOperation("预览")
    @GetMapping("/{id}")
    public ActionResult<PrintDevEntity> info(@PathVariable String id) {
        return ActionResult.success(iPrintDevService.getById(id));
    }

    /**
     * 查看所有模板
     *
     * @return 所有模板集合
     */
    @ApiOperation("列表")
    @GetMapping
    public ActionResult list(PaginationPrint paginationPrint) {
        List<PrintDevEntity> list = iPrintDevService.getList(paginationPrint);
        List<String> userId = list.stream().map(t -> t.getCreatorUserId()).collect(Collectors.toList());
        List<String> lastUserId = list.stream().map(t -> t.getLastModifyUserId()).collect(Collectors.toList());
        List<UserEntity> userEntities = userApi.getUserName(userId);
        List<UserEntity> lastUserIdEntities = userApi.getUserName(lastUserId);
        DictionaryTypeEntity typeEntity = dictionaryTypeService.getInfoByEnCode("printDev");
        List<DictionaryDataEntity> typeList = dictionaryDataService.getList(typeEntity.getId());
        List<PrintDevListVO> listVOS = new ArrayList<>();
        for (PrintDevEntity entity : list) {
            PrintDevListVO vo = JsonUtil.getJsonToBean(entity, PrintDevListVO.class);
            DictionaryDataEntity dataEntity = typeList.stream().filter(t -> t.getEnCode().equals(entity.getCategory())).findFirst().orElse(null);
            if (dataEntity != null) {
                vo.setCategory(dataEntity.getFullName());
            } else {
                vo.setCategory("");
            }
            //创建者
            UserEntity creatorUser = userEntities.stream().filter(t -> t.getId().equals(entity.getCreatorUserId())).findFirst().orElse(null);
            vo.setCreatorUser(creatorUser != null ? creatorUser.getRealName() + "/" + creatorUser.getAccount() : entity.getCreatorUserId());
            //修改人
            UserEntity lastModifyUser = lastUserIdEntities.stream().filter(t -> t.getId().equals(entity.getLastModifyUserId())).findFirst().orElse(null);
            vo.setLastModifyUser(lastModifyUser != null ? lastModifyUser.getRealName() + "/" + lastModifyUser.getAccount() : entity.getLastModifyUserId());
            listVOS.add(vo);
        }
        PaginationVO paginationVO = JsonUtil.getJsonToBean(paginationPrint, PaginationVO.class);
        return ActionResult.page(listVOS , paginationVO);
    }

    /**
     * 下拉列表
     *
     * @return 返回列表数据
     */
    @ApiOperation("下拉列表")
    @GetMapping("/Selector")
    public ActionResult<ListVO<PrintDevVO>> selectorList(Integer type){
        ListVO<PrintDevVO> vo = new ListVO<>();
        try{
            vo.setList(iPrintDevService.getTreeModel(type));
            return ActionResult.success(vo);
        }catch (Exception e){
            return ActionResult.fail(e.getMessage());
        }
    }

    /**
     * 根据sql获取内容
     * @param printDevSqlDataQuery 打印模板查询对象
     * @return 打印模板对应内容
     */
    @ApiOperation("Sql数据获取")
    @GetMapping("/Data")
    public ActionResult<Map<String, Object>> getFieldData(PrintDevDataQuery printDevSqlDataQuery) {
        String id = XSSEscape.escape(printDevSqlDataQuery.getId());
        String formId = XSSEscape.escape(printDevSqlDataQuery.getFormId());
        PrintDevEntity entity = iPrintDevService.getById(id);
        if(entity == null){
            return ActionResult.fail(MsgCode.PRI001.getMsg());
        }
        Map<String, Object> printDataMap;
        try {
            printDataMap = iPrintDevService.getDataBySql(
                    entity.getDbLinkId(),
                    entity.getSqlTemplate().replaceAll("@formId", "'" + formId + "'"));
        } catch (Exception e) {
            return ActionResult.fail(e.getMessage());
        }
        List<Map<String, Object>> headTableList = (List<Map<String, Object>>) printDataMap.get("headTable");
        printDataMap.remove("headTable");
        for (Map map : headTableList) {
            printDataMap.putAll(map);
        }
        Map<String, Object> dataMap = new HashMap<>(16);
        dataMap.put("printData", printDataMap);
        dataMap.put("printTemplate", entity.getPrintTemplate());
        List<OperatorRecordEntity> operatorRecordList = iPrintDevService.getFlowTaskOperatorRecordList(formId);
        dataMap.put("operatorRecordList", operatorRecordList);
        return ActionResult.success(dataMap);
    }

    /**
     * 获取打印模块字段信息
     *
     * @param printDevFieldsQuery 打印模板查询对象
     * @return 字段信息数据
     */
    @ApiOperation("Sql字段获取")
    @PostMapping("/Fields")
    public ActionResult<List<SumTree<PrintTableTreeModel>>> getFields(@RequestBody PrintDevFieldsQuery printDevFieldsQuery) {
        String dbLinkId = XSSEscape.escape(printDevFieldsQuery.getDbLinkId());
        try {
            List<SumTree<PrintTableTreeModel>> printTableFields = iPrintDevService.getPintTabFieldStruct(dbLinkId,
                    printDevFieldsQuery.getSqlTemplate().replaceAll("@formId", " null "));
            return ActionResult.success(printTableFields);
        } catch (Exception e) {
            return ActionResult.fail(e.getMessage());
        }
    }

    /*==========行为============*/

    /**
     * 导出打印模板备份json
     *
     * @param id 打印模板id
     */
    @ApiOperation("导出")
    @GetMapping("/{id}/Actions/Export")
    public ActionResult<DownloadVO> export(@PathVariable String id) {
        PrintDevEntity entity = iPrintDevService.getById(id);
        //导出文件
        DownloadVO downloadVO = fileApi.exportFile(new ExportModel(entity, fileApi.getPath(FileTypeConstant.TEMPORARY),
                userProvider.get().getId(), entity.getFullName(), ModuleTypeEnum.SYSTEM_PRINT.getTableName()));
        ActionResult success = ActionResult.success(downloadVO);
        return success;
    }

    /**
     * 导入打印模板备份json
     *
     * @param multipartFile 备份json文件
     * @return 执行结果标识
     */
    @ApiOperation("导入")
    @PostMapping(value = "/Actions/ImportData", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ActionResult<PageListVO<PrintDevEntity>> importData(@RequestPart("file") MultipartFile multipartFile) throws DataException {
        //判断是否为.json结尾
        if (FileUtil.existsSuffix(multipartFile, ModuleTypeEnum.SYSTEM_PRINT.getTableName())) {
            return ActionResult.fail(MsgCode.IMP002.get());
        }
        //读取文件内容
        String fileContent = FileUtil.getFileContent(multipartFile);
        try {
            PrintDevEntity entity = JsonUtil.getJsonToBean(fileContent, PrintDevEntity.class);
            //id为空切名称不存在时
            if (iPrintDevService.getById(entity.getId()) == null &&
                    !iPrintDevService.checkNameExist(entity.getFullName(), entity.getId())) {
                iPrintDevService.save(entity);
                return ActionResult.success(MsgCode.IMP001.get());
            }
        } catch (Exception e) {
            throw new DataException(MsgCode.IMP004.get());
        }
        return ActionResult.fail(MsgCode.IMP003.get());
    }

}
