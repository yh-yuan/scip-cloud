//package scip.base.controller;
//
//import io.swagger.annotations.Api;
//import io.swagger.annotations.ApiOperation;
//import scip.base.ActionResult;
//import scip.base.Pagination;
//import scip.base.UserInfo;
//import scip.base.entity.DbBackupEntity;
//import scip.base.model.dbbackup.DbBackupListVO;
//import scip.base.service.DbBackupService;
//import scip.base.vo.PaginationVO;
//import scip.util.FileUtil;
//import scip.util.JsonUtil;
//import scip.util.UploaderUtil;
//import scip.util.UserProvider;
//import scip.constant.FileTypeEnum;
//import scip.exception.DataException;
//import scip.file.FileApi;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.List;
//
///**
// * 数据备份
// *
// * @author scip
// * @version V1.0.0
// * @copyright scip
// *
// */
//@Api(tags = "数据备份", value = "DataBackup")
//@RestController
//@RequestMapping("/DataBackup")
//public class DataBackupController {
//
//    @Autowired
//    private DbBackupService dbBackupService;
//    @Autowired
//    private UserProvider userProvider;
//    @Autowired
//    private FileApi fileApi;
//
//    /**
//     * 列表
//     *
//     * @param pagination
//     * @return
//     */
//    @ApiOperation("获取数据备份列表(带分页)")
//    @GetMapping
//    public ActionResult list(Pagination pagination) {
//        UserInfo userInfo = userProvider.get();
//        List<DbBackupEntity> list = dbBackupService.getList(pagination);
//
//        PaginationVO paginationVO = JsonUtil.getJsonToBean(pagination, PaginationVO.class);
//        List<DbBackupListVO> listVos = JsonUtil.getJsonToList(list, DbBackupListVO.class);
//        for (DbBackupListVO dbList : listVos) {
//            String filePath = fileApi.getPath(FileTypeEnum.DATABACKUP) + dbList.getFileName();
//            if (FileUtil.fileIsFile(filePath)) {
//                dbList.setFileUrl(UploaderUtil.uploaderFile(dbList.getFileName() + "#dataBackup"));
//            }
//        }
//        return ActionResult.page(listVos, paginationVO);
//    }
//
//    /**
//     * 创建备份
//     *
//     * @return
//     */
//    @ApiOperation("添加数据备份")
//    @PostMapping
//    public ActionResult create() {
//        boolean flag = dbBackupService.dbBackup();
//        if (flag) {
//            return ActionResult.success("备份成功");
//        } else {
//            return ActionResult.fail("备份失败");
//        }
//    }
//
//    /**
//     * 删除
//     *
//     * @param id 主键值
//     * @return
//     */
//    @ApiOperation("删除数据备份")
//    @GetMapping("/Delete/{id}")
//    public ActionResult delete(@PathVariable("id") String id) throws DataException {
//        DbBackupEntity entity = dbBackupService.getInfo(id);
//        if (entity != null) {
//            dbBackupService.delete(entity);
//            return ActionResult.success("删除成功");
//        }
//        return ActionResult.fail("删除失败，数据不存在");
//    }
//}
