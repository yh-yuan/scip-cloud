package scip.file.fallback;

import scip.base.ActionResult;
import scip.model.ExportModel;
import scip.base.vo.DownloadVO;
import scip.file.FileApi;
import org.springframework.stereotype.Component;
import scip.model.FileParams;
import scip.model.PreviewParams;

/**
 * 降级处理
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Component
public class FileApiFallback implements FileApi {
    @Override
    public String getPath(String type) {
        System.out.println("调用失败!");
        return null;
    }

    @Override
    public DownloadVO exportFile(ExportModel exportModel) {
        return null;
    }

    @Override
    public String getLocalBasePath() {
        return null;
    }

    @Override
    public Boolean fileExists(String type, String fileName) {
        return false;
    }

    /**
     * @param previewParams
     * @return
     */
    @Override
    public ActionResult preview(PreviewParams previewParams) {
        return null;
    }

    @Override
    public ActionResult downloadUrl(String type, String fileName) {
        return null;
    }

    @Override
    public ActionResult downloadFileUrl(FileParams fileParams) {
        return null;
    }

}
