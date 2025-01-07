package scip.base.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import scip.annotation.HandleLog;
import scip.base.ActionResult;
import scip.base.BillRuleApi;
import scip.base.Pagination;
import scip.base.entity.BillRuleEntity;
import scip.base.entity.DictionaryDataEntity;
import scip.base.model.billrule.BillRuleCrForm;
import scip.base.model.billrule.BillRuleInfoVO;
import scip.base.model.billrule.BillRuleListVO;
import scip.base.model.billrule.BillRuleUpForm;
import scip.base.model.datainterface.PaginationDataInterface;
import scip.base.service.BillRuleService;
import scip.base.service.DictionaryDataService;
import scip.base.vo.DownloadVO;
import scip.base.vo.PaginationVO;
import scip.model.ExportModel;
import scip.permission.UserApi;
import scip.permission.entity.UserEntity;
import scip.util.FileUtil;
import scip.util.JsonUtil;
import scip.util.StringUtil;
import scip.util.UserProvider;
import scip.constant.FileTypeConstant;
import scip.emnus.ModuleTypeEnum;
import scip.exception.DataException;
import scip.file.FileApi;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.List;

/**
 * 单据规则
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Api(tags = "单据规则", value = "BillRule")
@RestController
@RequestMapping("/BillRule")
public class BillRuleController implements BillRuleApi {

    @Autowired
    private FileApi fileApi;
    @Autowired
    private UserProvider userProvider;
    @Autowired
    private BillRuleService billRuleService;
    @Autowired
    private UserApi userApi;
    @Autowired
    private DictionaryDataService dictionaryDataService;
    /**
     * 列表
     *
     * @param pagination
     * @return
     */
    @HandleLog(moduleName = "单据规则", requestMethod = "查询")
    @ApiOperation("获取单据规则列表(带分页)")
    @GetMapping
    public ActionResult list(PaginationDataInterface pagination) {
        List<BillRuleEntity> list = billRuleService.getList(pagination);
        List<BillRuleListVO> listVO = new ArrayList<>();
        list.forEach(entity->{
            BillRuleListVO vo = JsonUtil.getJsonToBean(entity, BillRuleListVO.class);
            if(StringUtil.isNotEmpty(entity.getCategory())){
                DictionaryDataEntity dictionaryDataEntity = dictionaryDataService.getInfo(entity.getCategory());
                vo.setCategory(dictionaryDataEntity!=null?dictionaryDataEntity.getFullName():null);
            }

            UserEntity userEntity = userApi.getInfoById(entity.getCreatorUserId());
            if(userEntity != null){
                vo.setCreatorUser(userEntity.getRealName() + "/" + userEntity.getAccount());
            }
            listVO.add(vo);
        });
        PaginationVO paginationVO = JsonUtil.getJsonToBean(pagination, PaginationVO.class);
        return ActionResult.page(listVO, paginationVO);
    }

    /**
     * 列表
     *
     * @return
     */
    @HandleLog(moduleName = "单据规则", requestMethod = "查询")
    @ApiOperation("获取单据规则下拉框")
    @GetMapping("/Selector")
    public ActionResult selectList(PaginationDataInterface pagination) {
        List<BillRuleEntity> list = billRuleService.getListByCategory(pagination.getCategoryId(),pagination);
        List<BillRuleListVO> listVO = new ArrayList<>();
        list.forEach(entity->{
            BillRuleListVO vo = JsonUtil.getJsonToBean(entity, BillRuleListVO.class);
            if(StringUtil.isNotEmpty(entity.getCategory())){
                vo.setCategory(dictionaryDataService.getInfo(entity.getCategory()).getFullName());
            }

            UserEntity userEntity = userApi.getInfoById(entity.getCreatorUserId());
            if(userEntity != null){
                vo.setCreatorUser(userEntity.getRealName() + "/" + userEntity.getAccount());
            }
            listVO.add(vo);
        });
        PaginationVO paginationVO = JsonUtil.getJsonToBean(pagination, PaginationVO.class);
        return ActionResult.page(listVO, paginationVO);
    }


    /**
     * 更新组织状态
     *
     * @param id 主键值
     * @return
     */
    @HandleLog(moduleName = "单据规则", requestMethod = "修改")
    @ApiOperation("更新单据规则状态")
    @PostMapping("/{id}/Actions/State")
    public ActionResult update(@PathVariable("id") String id) {
        BillRuleEntity entity = billRuleService.getInfo(id);
        if (entity != null) {
            if (entity.getEnabledMark() == 1) {
                entity.setEnabledMark(0);
            } else {
                entity.setEnabledMark(1);
            }
            billRuleService.update(entity.getId(), entity);
            return ActionResult.success("更新成功");
        }
        return ActionResult.fail("更新失败，数据不存在");
    }

    /**
     * 信息
     *
     * @param id 主键值
     * @return
     */
    @HandleLog(moduleName = "单据规则", requestMethod = "查询")
    @ApiOperation("获取单据规则信息")
    @GetMapping("/{id}")
    public ActionResult info(@PathVariable("id") String id) throws DataException {
        BillRuleEntity entity = billRuleService.getInfo(id);
        BillRuleInfoVO vo = JsonUtil.getJsonToBeanEx(entity, BillRuleInfoVO.class);
        return ActionResult.success(vo);
    }

    /**
     * 获取单据流水号
     *
     * @param enCode 参数编码
     * @return
     */
    @HandleLog(moduleName = "单据规则", requestMethod = "查询")
    @ApiOperation("获取单据流水号(工作流调用)")
    @GetMapping("/BillNumber/{enCode}")
    public ActionResult GetBillNumber(@PathVariable("enCode") String enCode) throws DataException {
        String data = billRuleService.getBillNumber(enCode, true);
        return ActionResult.success("获取成功", data);
    }

    /**
     * 新建
     *
     * @param billRuleCrForm 实体对象
     * @return
     */
    @HandleLog(moduleName = "单据规则", requestMethod = "新增")
    @ApiOperation("添加单据规则")
    @PostMapping
    public ActionResult create(@RequestBody @Valid BillRuleCrForm billRuleCrForm) {
        BillRuleEntity entity = JsonUtil.getJsonToBean(billRuleCrForm, BillRuleEntity.class);
        if (billRuleService.isExistByFullName(entity.getFullName(), entity.getId())) {
            return ActionResult.fail("名称不能重复");
        }
        if (billRuleService.isExistByEnCode(entity.getEnCode(), entity.getId())) {
            return ActionResult.fail("编码不能重复");
        }
        billRuleService.create(entity);
        return ActionResult.success("新建成功");
    }

    /**
     * 更新
     *
     * @param billRuleUpForm 实体对象
     * @param id             主键值
     * @return
     */
    @HandleLog(moduleName = "单据规则", requestMethod = "修改")
    @ApiOperation("修改单据规则")
    @PostMapping("/Update/{id}")
    public ActionResult update(@PathVariable("id") String id, @RequestBody BillRuleUpForm billRuleUpForm) {
        BillRuleEntity entity = JsonUtil.getJsonToBean(billRuleUpForm, BillRuleEntity.class);
        if (billRuleService.isExistByFullName(entity.getFullName(), id)) {
            return ActionResult.fail("名称不能重复");
        }
        if (billRuleService.isExistByEnCode(entity.getEnCode(), id)) {
            return ActionResult.fail("编码不能重复");
        }
        boolean flag = billRuleService.update(id, entity);
        if (flag == false) {
            return ActionResult.fail("更新失败，数据不存在");
        }
        return ActionResult.success("更新成功");
    }

    /**
     * 删除
     *
     * @param id 主键值
     * @return
     */
    @HandleLog(moduleName = "单据规则", requestMethod = "删除")
    @ApiOperation("删除单据规则")
    @GetMapping("/Delete/{id}")
    public ActionResult delete(@PathVariable("id") String id) {
        BillRuleEntity entity = billRuleService.getInfo(id);
        if (entity != null) {
            if (!StringUtils.isEmpty(entity.getOutputNumber())) {
                return ActionResult.fail("单据已经被使用,不允许被删除");
            } else {
                billRuleService.delete(entity);
                return ActionResult.success("删除成功");
            }
        }
        return ActionResult.fail("删除失败，数据不存在");
    }

    /**
     * 获取单据缓存
     *
     * @param enCode 参数编码
     * @return
     */
    @Override
    @ApiOperation("获取单据缓存")
    @GetMapping("/useBillNumber/{enCode}")
    public ActionResult useBillNumber(@PathVariable("enCode") String enCode) {
        billRuleService.useBillNumber(enCode);
        return ActionResult.success();
    }

    /**
     * 获取单据流水号
     *
     * @param enCode 参数编码
     * @return
     */
    @Override
    @ApiOperation("获取单据流水号(工作流调用)")
    @GetMapping("/getBillNumber/{enCode}")
    public ActionResult getBillNumber(@PathVariable("enCode") String enCode) throws DataException {
        Object data = billRuleService.getBillNumber(enCode, false);
        return ActionResult.success(data);
    }

    /**
     * 导出单据规则
     * @param id 打印模板id
     */
    @HandleLog(moduleName = "单据规则", requestMethod = "导出")
    @ApiOperation("导出")
    @GetMapping("/{id}/Action/Export")
    public ActionResult export (@PathVariable String id){
        BillRuleEntity entity = billRuleService.getInfo(id);
        //导出文件
        DownloadVO downloadVO=fileApi.exportFile(new ExportModel(entity,fileApi.getPath(FileTypeConstant.TEMPORARY),UserProvider.getToken(), entity.getFullName(), ModuleTypeEnum.SYSTEM_BILLRULE.getTableName()));
        return ActionResult.success(downloadVO);
    }

    /**
     * 导入单据规则
     * @param multipartFile 备份json文件
     * @return 执行结果标识
     */
    @HandleLog(moduleName = "单据规则", requestMethod = "导入")
    @ApiOperation("导入")
    @PostMapping(value = "/Action/Import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ActionResult importData (@RequestPart("file") MultipartFile multipartFile) throws DataException{
        //判断是否为.json结尾
        if (FileUtil.existsSuffix(multipartFile, ModuleTypeEnum.SYSTEM_BILLRULE.getTableName())) {
            return ActionResult.fail("导入文件格式错误");
        }
        //获取文件内容
        String fileContent = FileUtil.getFileContent(multipartFile);
        BillRuleEntity entity = JsonUtil.getJsonToBean(fileContent, BillRuleEntity.class);
        return billRuleService.ImportData(entity);
    }

}
