//package scip.file.fallback;
//
//import scip.file.FileUploadApi;
//import scip.util.FileUtil;
//import scip.util.context.SpringContext;
//import org.springframework.web.multipart.MultipartFile;
//
//import java.io.IOException;
//
///**
// * 上传工具类（为与单体保持同步）
// *
// * @author scip YanYu
// * @version V1.0.0
// * @copyright 上海建科
// *
// */
//public class UploadUtil {
//
//    public static FileUploadApi fileUploadApi = SpringContext.getBean(FileUploadApi.class);
//
//    public static void uploadFile(String bucketName, String fileName, MultipartFile multipartFile){
//        fileUploadApi.uploadFile(multipartFile, bucketName, fileName);
//    }
//
//}
