package scip.file.fallback;

import cn.scip.spring.file.storage.FileInfo;

import scip.file.FileUploadApi;
import scip.model.MinioCopyObjectModel;
import scip.model.upload.UploadFileModel;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;


/**
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Component
public class FileUploadApiFallback implements FileUploadApi {
    @Override
    public FileInfo uploadFile(MultipartFile multipartFile, String folderName, String fileName) {
        return null;
    }

    @Override
    public FileInfo uploadFile(MultipartFile multipartFile, String folderName, String type, String fileName) {
        return null;
    }


    @Override
    public void copyObject(MinioCopyObjectModel model) {

    }

    @Override
    public byte[] getByte(String fileName, String folderName) {
        return new byte[0];
    }

    @Override
    public List getFileList(String folderName) {
        return new ArrayList();
    }

    @Override
    public void downToLocal(UploadFileModel model) {

    }

    @Override
    public void downFile(UploadFileModel model) {

    }

    @Override
    public byte[] downFileByte(UploadFileModel model) {
        return new byte[0];
    }

    @Override
    public FileInfo getFile(String fileId) {
        return null;
    }

}
