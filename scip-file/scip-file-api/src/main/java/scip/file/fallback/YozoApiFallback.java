package scip.file.fallback;

import scip.base.ActionResult;
import scip.base.vo.PaginationVO;
import scip.file.YozoApi;

import scip.model.YozoFileParams;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
/**
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Component
public class YozoApiFallback implements YozoApi {
    @Override
    public ActionResult getUrl(YozoFileParams params) {
        return null;
    }

    @Override
    public ActionResult upload(MultipartFile file) throws IOException {
        return null;
    }

    @Override
    public ActionResult newCreate(String fileName, String templateType) {
        return null;
    }

    @Override
    public ActionResult uploadByHttp(String fileUrl) {
        return null;
    }

    @Override
    public String downloadFile(String fileVersionId) {
        return null;
    }

    @Override
    public ActionResult deleteVersion(String fileVersionId) {
        return null;
    }

    @Override
    public ActionResult batchDelete(String[] fileVersionIds) {
        return null;
    }

    @Override
    public ActionResult editFile(String fileVersionId) {
        return null;
    }

    @Override
    public ActionResult documentList(PaginationVO pageModel) {
        return null;
    }

    @Override
    public ActionResult updateFile(String fileVersionId) {
        return null;
    }
}
