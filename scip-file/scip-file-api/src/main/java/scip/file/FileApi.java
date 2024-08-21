package scip.file;

import io.swagger.annotations.ApiOperation;
import scip.base.ActionResult;
import scip.file.fallback.FileApiFallback;
import scip.model.ExportModel;
import scip.base.vo.DownloadVO;
import scip.model.FileParams;
import scip.model.PreviewParams;
import scip.utils.FeignName;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

/**
 * 通过api调用文件路径
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@FeignClient(name = FeignName.FILE_SERVER_NAME, fallback = FileApiFallback.class)
public interface FileApi {
    /**
     * 通过type获取路径
     *
     * @param type 类型
     * @return
     */
    @GetMapping("/getPath/{type}")
    String getPath(@PathVariable("type") String type);

    /**
     * 导出
     * @param exportModel
     * @return
     */
    @PostMapping("/export")
    DownloadVO exportFile(@RequestBody ExportModel exportModel);

    /**
     * 获取本地保存路径
     *
     * @param
     * @return
     */
    @GetMapping("/getLocalBasePath")
    String getLocalBasePath();

    /**
     * 获取当前存储平台
     * @return
     */
    @GetMapping("/fileExists")
    Boolean fileExists(@RequestParam("type") String type, @RequestParam("fileName") String fileName);

    /**
     * 预览
     * @param previewParams
     * @return
     */
    @GetMapping("/Preview")
    ActionResult preview(PreviewParams previewParams);

    /**
     * 下载
     * @param type fileName
     * @return
     */
    @GetMapping("/Download/{type}/{fileName}")
    ActionResult downloadUrl(@PathVariable("type") String type, @PathVariable("fileName") String fileName);

    /**
     * 下载
     * @param fileParams
     * @return
     */
    @PostMapping("/DownloadFile")
    ActionResult downloadFileUrl(@RequestBody FileParams fileParams);

}
