package scip.controller.file;

import cn.scip.spring.file.storage.FileInfo;
import scip.base.vo.DownloadVO;
import scip.constant.DbSensitiveConstant;
import scip.util.FileUploadUtils;
import scip.util.JsonUtil;
import scip.util.StringUtil;
import scip.util.UploaderUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

/**
 * 数据接口文件导入导出
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Component
@Slf4j
public class DataFileExport implements FileExport {

    @Override
    public DownloadVO exportFile(Object clazz, String filePath, String id, String fileName, String tableName) {
        fileName = containsSensitive(fileName);
        //model拼凑成Json字符串
        String json = JsonUtil.getObjectToString(clazz);
        if (json == null) {
            json = "";
        }
        //写入到文件中
        /** 2.写入到文件中 */
        fileName += System.currentTimeMillis() + "." + tableName;
        //是否需要上产到存储空间
        FileInfo fileInfo = FileUploadUtils.uploadFile(json.getBytes(StandardCharsets.UTF_8), filePath, fileName);
        //生成下载下载文件路径
        DownloadVO vo = DownloadVO.builder().name(fileInfo.getFilename()).url(UploaderUtil.uploaderFile(fileInfo.getFilename() + "#" + "export") + "&name=" + fileName).build();
        return vo;
    }

    /**
     * 替换敏感字
     *
     * @param fileName
     * @return
     */
    private String containsSensitive(String fileName) {
        if (StringUtil.isNotEmpty(fileName)) {
            String[] split = DbSensitiveConstant.FILE_SENSITIVE.split(",");
            for (String str : split) {
                fileName = fileName.replaceAll(str, "");
            }
        }
        return fileName;
    }

}
