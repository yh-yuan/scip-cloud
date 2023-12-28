package scip.controller;

import cn.hutool.core.io.FileUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import scip.base.ActionResult;
import scip.base.Page;
import scip.emnus.FilePreviewTypeEnum;
import scip.constant.FileTypeConstant;
import scip.exception.DataException;
import scip.file.FileApi;
import scip.file.FileUploadApi;
import scip.file.YozoApi;
import scip.model.YozoFileParams;
import scip.model.YozoParams;
import scip.model.FileListVO;
import scip.model.upload.UploadFileModel;
import scip.provider.file.FileUploadProvider;
import scip.util.FileDownloadUtil;
import scip.util.NoDataSourceBind;
import scip.util.StringUtil;
import scip.util.XSSEscape;
import scip.utils.SplicingUrlUtil;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.UnsupportedEncodingException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 文档在线预览
 *
 * @author scip开发平台组
 * @version V1.0.0
 * @copyright scip
 *
 */
@Api(tags = "文档在线预览", value = "DocumentPreview")
@RestController
@RequestMapping("/DocumentPreview")
public class DocumentPreviewController {

    @Autowired
    private FileApi fileApi;
    @Autowired
    private YozoApi yozoApi;
    @DubboReference
    private FileUploadProvider fileUploadProvider;
    @Autowired
    private FileUploadApi fileUploadApi;

    /**
     * 列表
     *
     * @param page
     * @return
     */
    @ApiOperation("获取文档列表")
    @GetMapping
    public ActionResult list(Page page) {
        List<FileListVO> fileList = fileUploadApi.getFileList(fileApi.getPath(FileTypeConstant.DOCUMENTPREVIEW));
        fileList.stream().forEach(t -> {
            if (t.getFileName() != null) {
                String[] split = t.getFileName().split("/");
                if (split.length > 0) {
                    t.setFileName(split[split.length - 1]);
                }
            }
        });
        if (StringUtil.isNotEmpty(page.getKeyword())) {
            fileList = fileList.stream().filter(t -> t.getFileName().contains(page.getKeyword())).collect(Collectors.toList());
        }
        return ActionResult.success(fileList);
    }

    /**
     * 永中文件预览
     *
     * @param fileId 文件标记
     * @return
     */
    @ApiOperation("文件预览")
    @GetMapping("/{fileId}/Preview")
    public ActionResult filePreview(@PathVariable("fileId") String fileId,YozoFileParams params,String previewType) throws UnsupportedEncodingException {
        List<FileListVO> fileList = fileUploadApi.getFileList(fileApi.getPath(FileTypeConstant.DOCUMENTPREVIEW));
        FileListVO fileListVO = fileList.get(Integer.parseInt(fileId));
        if (fileListVO == null) {
            return ActionResult.fail("文件找不到!");
        }
        if (fileListVO.getFileName() != null) {
            String[] split = fileListVO.getFileName().split("/");
            if (split.length > 0) {
                fileListVO.setFileName(split[split.length - 1]);
            }
        }
        String url = YozoParams.scip_DOMAINS + "/api/extend/DocumentPreview/down/" + fileListVO.getFileName();
        String urlPath;
        if (previewType.equals(FilePreviewTypeEnum.YOZO_ONLINE_PREVIEW.getType())){
            params.setUrl(url);
            urlPath = SplicingUrlUtil.getPreviewUrl(params);
            return ActionResult.success("success", XSSEscape.escape(urlPath));
        }
        return ActionResult.success("success",url);
    }


    /**
     * 文件下载url
     */
    @NoDataSourceBind()
    @GetMapping("/down/{fileName}")
    public void pointDown(@PathVariable("fileName") String fileName) throws DataException {
        String path = fileApi.getPath(FileTypeConstant.DOCUMENTPREVIEWPATH);
        boolean exists = fileApi.fileExists(path, fileName);
        if (!exists) {
            throw new DataException("下载失败");
        }
        byte[] bytes = fileUploadApi.downFileByte(new UploadFileModel(null, path, fileName));
        FileDownloadUtil.downloadFile(bytes, fileName, null);
    }


    /**
     * 说明 采用永中url方式预览时，请注意域名是否对应
     * @param previewType
     * @param params
     * @return
     */
    public  ActionResult previewType(String previewType, YozoFileParams params){
        if (params.getUrl() == null ) {
            return ActionResult.fail("请输入预览的url");
        }
        if (previewType.equals(FilePreviewTypeEnum.YOZO_ONLINE_PREVIEW.getType())){
            return yozoApi.getUrl(params);
        }
        return ActionResult.fail("请选择正确的预览方式");
    }

}
