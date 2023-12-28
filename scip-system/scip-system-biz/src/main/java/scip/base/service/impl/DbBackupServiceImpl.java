//package scip.base.service.impl;
//
//import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
//import com.baomidou.mybatisplus.core.metadata.IPage;
//import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
//import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
//import scip.base.Pagination;
//import scip.base.entity.DbBackupEntity;
//import scip.base.mapper.DbBackupMapper;
//import scip.base.service.DbBackupService;
//import scip.constant.FileTypeEnum;
//import scip.file.FileApi;
//import scip.model.upload.UploadFileModel;
//import scip.provider.file.FileUploadProvider;
//import scip.database.source.impl.DbMySQL;
//import scip.database.source.impl.DbOracle;
//import scip.database.source.impl.DbSQLServer;
//import scip.database.util.*;
//import scip.util.FileUtil;
//import scip.util.RandomUtil;
//import scip.util.UserProvider;
//import org.apache.dubbo.config.annotation.DubboReference;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//import java.io.File;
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
//@Service
//public class DbBackupServiceImpl extends ServiceImpl<DbBackupMapper, DbBackupEntity> implements DbBackupService {
//
//    @Autowired
//    private UserProvider userProvider;
//    @Autowired
//    private DataSourceUtil dataSourceUtils;
//    @Autowired
//    private FileApi fileApi;
//    @DubboReference
//    private FileUploadProvider fileUploadProvider;
//
//    @Override
//    public List<DbBackupEntity> getList(Pagination pagination) {
//        QueryWrapper<DbBackupEntity> queryWrapper = new QueryWrapper<>();
//        queryWrapper.lambda().orderByAsc(DbBackupEntity::getSortCode);
//        if (pagination.getKeyword() != null) {
//            queryWrapper.lambda().and(
//                    t -> t.like(DbBackupEntity::getFileName, pagination.getKeyword())
//                            .or().like(DbBackupEntity::getBackupDbName, pagination.getKeyword())
//            );
//        }
//        //排序
//        queryWrapper.lambda().orderByDesc(DbBackupEntity::getCreatorTime);
//        Page<DbBackupEntity> page = new Page<>(pagination.getCurrentPage(), pagination.getPageSize());
//        IPage<DbBackupEntity> userIPage = this.page(page, queryWrapper);
//        return pagination.setData(userIPage.getRecords(), page.getTotal());
//    }
//
//    @Override
//    public DbBackupEntity getInfo(String id) {
//        QueryWrapper<DbBackupEntity> queryWrapper = new QueryWrapper<>();
//        queryWrapper.lambda().eq(DbBackupEntity::getId, id);
//        return this.getOne(queryWrapper);
//    }
//
//    @Override
//    public void delete(DbBackupEntity entity) {
//        if (entity != null) {
//            //删除文件
//            FileUtil.deleteFile(fileApi.getPath(FileTypeEnum.DATABACKUP) + entity.getFileName());
//            this.removeById(entity.getId());
//        }
//    }
//
//    @Override
//    public void create(DbBackupEntity entity) {
//        entity.setId(RandomUtil.uuId());
//        entity.setSortCode(RandomUtil.parses());
//        entity.setCreatorUserId(userProvider.get().getUserId());
//        this.save(entity);
//    }
//
//    @Override
//    public boolean dbBackup() {
//        boolean flag = false;
//        String path = fileApi.getPath(FileTypeEnum.DATABACKUP);
//        String filePath = null;
//        String fileName = null;
//        if (DbTypeUtil.checkMySQL(dataSourceUtils)) {
//            fileName = RandomUtil.uuId() + ".sql";
//            String url = DbTypeUtil.getUrl(dataSourceUtils);
//            String[] dataUrl = url.substring(0, url.lastIndexOf("?")).split("/");
//            String host = dataUrl[2].split(":")[0];
//            String dbName = dataUrl[3];
//            //备份数据
//            filePath = DbMySQL.mysqlBackUp(host, dataSourceUtils.getUserName(), dataSourceUtils.getPassword(), dbName, path, fileName);
//            File file = new File(path + fileName);
//            if (file.isFile()) {
//                //备份记录
//                DbBackupEntity entity = new DbBackupEntity();
//                entity.setId(RandomUtil.uuId());
//                entity.setFileName(fileName);
//                entity.setFilePath(path + fileName);
//                entity.setFileSize(FileUtil.getSize(String.valueOf(file.length())));
//                entity.setCreatorUserId(userProvider.get().getUserId());
//                this.save(entity);
//                flag = true;
//            }
//        } else if (DbTypeUtil.checkSQLServer(dataSourceUtils)) {
//            fileName = RandomUtil.uuId() + ".bak";
//            String url = DbTypeUtil.getUrl(dataSourceUtils);
//            String[] dataUrl = url.substring(0, url.lastIndexOf(";")).split("/");
//            String host = dataUrl[2].split(":")[0];
//            String post = dataUrl[2].split(":")[1];
//            String dataseName = url.split("=")[1];
//            //备份数据
//            filePath = DbSQLServer.serverBackUp(dataSourceUtils.getUserName(), dataSourceUtils.getPassword(), host, Integer.parseInt(post), path, fileName, dataseName);
//            File file = new File(path + fileName);
//            if (file.isFile()) {
//                //备份记录
//                DbBackupEntity entity = new DbBackupEntity();
//                entity.setId(RandomUtil.uuId());
//                entity.setFileName(fileName);
//                entity.setFilePath(path + fileName);
//                entity.setFileSize(FileUtil.getSize(String.valueOf(file.length())));
//                entity.setCreatorUserId(userProvider.get().getUserId());
//                this.save(entity);
//                flag = true;
//            }
//        } else if (DbTypeUtil.checkOracle(dataSourceUtils)) {
//            fileName = RandomUtil.uuId() + ".dmp";
//            String url = DbTypeUtil.getUrl(dataSourceUtils);
//            String[] dataUrl = url.split("@")[1].split(":");
//            String host = dataUrl[0];
//            String sid = dataUrl[2];
//            //备份数据
//            filePath = DbOracle.oracleBackUp(dataSourceUtils.getUserName(), dataSourceUtils.getPassword(), host, sid, path, fileName);
//            File file = new File(path + fileName);
//            if (file.isFile()) {
//                //备份记录
//                DbBackupEntity entity = new DbBackupEntity();
//                entity.setId(RandomUtil.uuId());
//                entity.setFileName(fileName);
//                entity.setFilePath(path + fileName);
//                entity.setFileSize(FileUtil.getSize(String.valueOf(file.length())));
//                entity.setCreatorUserId(userProvider.get().getUserId());
//                this.save(entity);
//                flag = true;
//            }
//        }
//        //上传到远端
//        fileUploadProvider.uploadFiles(new UploadFileModel(filePath, FileTypeEnum.DATABACKUP.toLowerCase(), fileName));
//        return flag;
//    }
//}
