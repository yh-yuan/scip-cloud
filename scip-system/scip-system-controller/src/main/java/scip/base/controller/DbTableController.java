package scip.base.controller;

import com.alibaba.fastjson.JSONObject;
import com.google.common.base.CaseFormat;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import scip.base.ActionResult;
import scip.base.DataModelApi;
import scip.base.Page;
import scip.base.entity.PrintDevEntity;
import scip.base.model.dbtable.dto.DbTableFieldDTO;
import scip.base.model.dbtable.vo.DbFieldVO;
import scip.base.model.dbtable.vo.DbTableInfoVO;
import scip.base.service.DbTableService;
import scip.base.vo.DownloadVO;
import scip.base.vo.ListVO;
import scip.base.vo.PageListVO;
import scip.base.vo.PaginationVO;
import scip.constant.MsgCode;
import scip.database.model.dbfield.DbFieldModel;
import scip.database.model.dbtable.DbTableFieldModel;
import scip.database.model.page.DbTableDataForm;
import scip.database.sql.util.SqlFrameUtil;
import scip.constant.FileTypeConstant;
import scip.emnus.ModuleTypeEnum;
import scip.file.FileApi;
import scip.model.ExportModel;
import scip.util.*;
import scip.exception.DataException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 数据建模
 *
 * @author scip YANYU
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Api(tags = "数据建模", value = "DataModel")
@RestController
@RequestMapping("/DataModel")
public class DbTableController implements DataModelApi {

    @Autowired
    private DbTableService dbTableService;
    @Autowired
    private FileApi fileApi;
    @Autowired
    private UserProvider userProvider;

    /**
     * 1:列表
     *
     * @param id 连接id
     * @param page 关键词
     * @return 数据库表列表
     * @throws DataException ignore
     */
    @ApiOperation("获取数据库表列表")
    @GetMapping("/{id}/Tables")
    public ActionResult<ListVO<DbTableFieldModel>> getList(@PathVariable("id") String id, Page page) throws Exception {
        List<DbTableFieldModel> data = dbTableService.getList(XSSEscape.escape(id));
        if(StringUtil.isNotEmpty(page.getKeyword())){
            // 过滤不符条件的元素
            String keyWord = SqlFrameUtil.keyWordTrim(page.getKeyword()).toLowerCase();
            data = data.stream().filter(t->t.getComment()!=null &&
                    t.getComment().toLowerCase().contains(keyWord) ||
                            t.getTable().toLowerCase().contains(keyWord)
            ).collect(Collectors.toList());
        }
        ListVO<DbTableFieldModel> vo = new ListVO<>();
        vo.setList(data);
        return ActionResult.success(vo);
    }

    /**
     * 2:预览数据库表
     *
     * @param dbTableDataForm 查询条件
     * @param linkId 接Id
     * @param tableName 表名
     * @return 数据库表
     * @throws Exception ignore
     */
    @ApiOperation("预览数据库表")
    @GetMapping("/{linkId}/Table/{tableName}/Preview")
    public ActionResult<PageListVO<Map<String, Object>>> data(DbTableDataForm dbTableDataForm, @PathVariable("linkId") String linkId, @PathVariable("tableName") String tableName) throws Exception {
        String escape = XSSEscape.escape(linkId);
        String escapeTableName = XSSEscape.escape(tableName);
        List<Map<String, Object>> data = dbTableService.getData(dbTableDataForm, escape, escapeTableName);
        PaginationVO paginationVO = JsonUtilEx.getJsonToBeanEx(dbTableDataForm, PaginationVO.class);
        return ActionResult.page(data, paginationVO);
    }

    /**
     * 3:列表
     *
     * @param linkId 数据连接ID
     * @param tableName 表名
     * @return 列表
     * @throws DataException ignore
     */
    @GetMapping("/{linkId}/Tables/{tableName}/Fields/Selector")
    @ApiOperation("获取数据库表字段下拉框列表")
    public ActionResult<ListVO<DbFieldVO>> selectorList(@PathVariable("linkId") String linkId, @PathVariable("tableName") String tableName) throws Exception {
        List<DbFieldModel> data = dbTableService.getFieldList(linkId, tableName);
        List<DbFieldVO> vos = JsonUtil.getJsonToList(data, DbFieldVO.class);
        ListVO<DbFieldVO> vo = new ListVO<>();
        vo.setList(vos);
        return ActionResult.success(vo);
    }

    /**
     * 4:字段列表
     *
     * @param linkId 连接Id
     * @param tableName 表名
     * @param type 类型
     * @return 段列表
     * @throws DataException ignore
     */
    @ApiOperation("获取数据库表字段列表")
    @GetMapping("/{linkId}/Tables/{tableName}/Fields")
    public ActionResult<ListVO<DbFieldVO>> fieldList(@PathVariable("linkId") String linkId, @PathVariable("tableName") String tableName, String type) throws Exception {
        List<DbFieldModel> data = dbTableService.getFieldList(linkId, tableName);
        List<DbFieldVO> vos = JsonUtil.getJsonToList(data, DbFieldVO.class);
        for (DbFieldVO vo : vos) {
            if ("1".equals(type)) {
                String name = vo.getField().toLowerCase().replaceAll("f_", "");
                vo.setField(CaseFormat.LOWER_UNDERSCORE.to(CaseFormat.LOWER_CAMEL, name));
            }
        }
        ListVO<DbFieldVO> vo = new ListVO<>();
        vo.setList(vos);
        return ActionResult.success(vo);
    }

    /**
     * 5:编辑显示 - 表、字段信息
     *
     * @param dbLinkId 连接Id
     * @param tableName  表名
     * @return 表、字段信息
     * @throws DataException ignore
     */
    @ApiOperation("获取表及表字段信息")
    @GetMapping("/{dbLinkId}/Table/{tableName}")
    public ActionResult<DbTableInfoVO> get(@PathVariable("dbLinkId") String dbLinkId, @PathVariable("tableName") String tableName) throws Exception {
        return ActionResult.success(new DbTableInfoVO(dbTableService.getTable(dbLinkId, tableName), dbTableService.getFieldList(dbLinkId, tableName)));
    }

    /**
     * 6:新建表
     *
     * @param linkId 连接Id
     * @return 执行结果
     * @throws DataException ignore
     */
    @ApiOperation("新建")
    @PostMapping("/{linkId}/Table")
    public ActionResult<String> create(@PathVariable("linkId") String linkId, @RequestBody @Valid DbTableFieldDTO dbTableFieldDTO) throws Exception {
        int status = dbTableService.createTable(dbTableFieldDTO.getCreDbTableModel(linkId));
        if (status == 1) {
            return ActionResult.success(MsgCode.SU001.get());
        } else if (status == 0) {
            return ActionResult.fail("表名称不能重复");
        } else {
            return ActionResult.fail("添加失败");
        }
    }

    /**
     * 7:更新
     *
     * @param linkId 连接Id
     * @return 执行结果
     * @throws DataException ignore
     */
    @ApiOperation("更新")
    @PostMapping("/Update/{linkId}/Table")
    public ActionResult<String> update(@PathVariable("linkId") String linkId, @RequestBody @Valid DbTableFieldDTO dbTableFieldDTO) throws Exception {
        DbTableFieldModel dbTableModel = dbTableFieldDTO.getUpDbTableModel(linkId);
        // 当修改表名时，验证是否与其他表名重名
        if(!dbTableModel.getUpdateNewTable().equals(dbTableModel.getUpdateOldTable())){
            if(dbTableService.isExistTable(linkId, dbTableModel.getUpdateNewTable())){
                return ActionResult.fail("表名称不能重复");
            }
        }
        dbTableService.update(dbTableModel);
        return ActionResult.success(MsgCode.SU004.get());
    }

    /**
     * 8:更新
     *
     * @param linkId 连接Id
     * @return 执行结果
     * @throws DataException ignore
     */
    @ApiOperation("添加字段")
    @PostMapping("/{linkId}/addFields")
    public ActionResult<String> addField(@PathVariable("linkId") String linkId, @RequestBody @Valid DbTableFieldDTO dbTableFieldDTO) throws Exception {
        DbTableFieldModel dbTableModel = dbTableFieldDTO.getUpDbTableModel(linkId);
        dbTableService.addField(dbTableModel);
        return ActionResult.success(MsgCode.SU004.get());
    }

    /**
     * 9:删除
     *
     * @param linkId 连接Id
     * @param tableName 表名
     * @return 执行结果
     * @throws DataException ignore
     */
    @ApiOperation("删除")
    @GetMapping("/Delete/{linkId}/Table/{tableName}")
    public ActionResult<String> delete(@PathVariable("linkId") String linkId, @PathVariable("tableName") String tableName) throws Exception {
        dbTableService.delete(linkId, tableName);
        return ActionResult.success(MsgCode.SU003.get());
    }

    /**
     * 10:导入
     *
     * @param linkId 连接id
     * @param multipartFile 文件
     * @return 执行结果
     * @throws DataException ignore
     */
    @ApiOperation("导入")
    @PostMapping(value = "/{linkId}/Action/Import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ActionResult<PageListVO<PrintDevEntity>> importData(@PathVariable String linkId, @RequestPart("file") MultipartFile multipartFile) throws DataException {
        //判断是否为.json结尾
        if (FileUtil.existsSuffix(multipartFile, ModuleTypeEnum.SYSTEM_DBTABLE.getTableName())) {
            return ActionResult.fail(MsgCode.IMP002.get());
        }
        //读取文件内容
        String fileContent = FileUtil.getFileContent(multipartFile, fileApi.getPath(FileTypeConstant.TEMPORARY));
        try {
            DbTableFieldModel dbTableFieldModel = JSONObject.parseObject(fileContent, DbTableFieldModel.class);
            dbTableFieldModel.setDbLinkId(linkId);
            int i = dbTableService.createTable(dbTableFieldModel);
            if(i == 1){
                return ActionResult.success(MsgCode.IMP001.get());
            }else {
                return ActionResult.fail(MsgCode.DB007.get());
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new DataException(MsgCode.IMP004.get());
        }
    }

    /**
     * 导出
     *
     * @param tableName 表明
     * @param linkId    连接id
     * @return ignore
     */
    @ApiOperation("导出")
    @GetMapping("/{linkId}/Table/{tableName}/Action/Export")
    public ActionResult<DownloadVO> export(@PathVariable String tableName, @PathVariable String linkId) throws Exception{
        DbTableFieldModel dbTable = dbTableService.getDbTableModel(linkId, tableName);
        //导出文件
        DownloadVO downloadVO = fileApi.exportFile(new ExportModel(dbTable, fileApi.getPath(FileTypeConstant.TEMPORARY),
                            userProvider.get().getId(), dbTable.getTable(), ModuleTypeEnum.SYSTEM_DBTABLE.getTableName()));
        return ActionResult.success(downloadVO);
    }

    @Override
    @PostMapping("/createTable")
    public void createTable(@RequestBody List<DbTableFieldModel> dbTableList) throws Exception {
        for (DbTableFieldModel dbTable : dbTableList) {
            dbTableService.createTable(dbTable);
        }
    }

    @Override
    @PostMapping("/addField")
    public void addField(@RequestBody DbTableFieldModel dbTable) throws Exception {
        dbTableService.addField(dbTable);
    }

    @Override
    @GetMapping("/getDbTableModel/{linkId}/{table}")
    public DbTableFieldModel getDbTableModel(@PathVariable("linkId") String linkId, @PathVariable("table") String  table) throws Exception {
        return dbTableService.getDbTableModel(linkId, table);
    }

}
