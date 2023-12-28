package scip.controller.file;

import scip.base.vo.DownloadVO;

/**
 * 导入导出工厂类
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
public interface FileExport {

    /**
     *  导出
     * @param clazz         要转成Json的类
     * @param filePath      写入位置
     * @param id            id
     * @param fileName      文件名
     * @param tableName 表明
     * @return
     */
    DownloadVO exportFile(Object clazz, String filePath, String id, String fileName, String tableName);

}
