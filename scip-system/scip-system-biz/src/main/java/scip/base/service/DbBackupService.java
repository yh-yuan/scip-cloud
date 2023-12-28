//package scip.base.service;
//
//import com.baomidou.mybatisplus.extension.service.IService;
//import scip.base.Pagination;
//import scip.base.entity.DbBackupEntity;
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
//public interface DbBackupService extends IService<DbBackupEntity> {
//
//    /**
//     * 列表
//     *
//     * @param pagination 条件
//     * @return
//     */
//    List<DbBackupEntity> getList(Pagination pagination);
//
//    /**
//     * 信息
//     *
//     * @param id 主键值
//     * @return
//     */
//    DbBackupEntity getInfo(String id);
//
//    /**
//     * 删除
//     *
//     * @param entity 实体对象
//     */
//    void delete(DbBackupEntity entity);
//
//    /**
//     * 创建
//     *
//     * @param entity 实体对象
//     */
//    void create(DbBackupEntity entity);
//
//    /**
//     * 备份
//     * @return
//     */
//    boolean dbBackup();
//}
