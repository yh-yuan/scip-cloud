package scip.message.util;

import scip.constant.FileTypeConstant;
import scip.model.upload.UploadFileModel;
import scip.provider.file.FileUploadProvider;
import scip.util.StringUtil;
import scip.util.context.SpringContext;
import org.apache.commons.codec.binary.Base64;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

/**
 *
 * @author scip开发平台组
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
public class Base64Util {

    private static FileUploadProvider fileUploadProvider = SpringContext.getBean(FileUploadProvider.class);

    /**
     * 把文件转化为base64.
     *
     * @param filePath 源文件路径
     */
    public static String fileToBase64(String filePath) {
        if (!StringUtil.isEmpty(filePath)) {
            try {
                byte[] bytes = Files.readAllBytes(Paths.get(filePath));
                return Base64.encodeBase64String(bytes);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return null;
    }

    /**
     * base64转化为文件.
     *
     * @param base64   base64
     * @param filePath 目标文件路径
     */
    public static void base64ToFile(String base64, String filePath, String fileName) {
        try {
            Files.write(Paths.get(filePath), Base64.decodeBase64(base64), StandardOpenOption.CREATE);
            fileUploadProvider.uploadFiles(new UploadFileModel(filePath, FileTypeConstant.IM, fileName));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
