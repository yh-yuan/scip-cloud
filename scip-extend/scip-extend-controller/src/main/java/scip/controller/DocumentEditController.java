package scip.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import scip.base.ActionResult;
import scip.base.vo.PaginationVO;
import scip.emnus.FilePreviewTypeEnum;
import scip.file.YozoApi;
import scip.model.SuffixParams;
import scip.model.YozoFileParams;
import scip.model.YozoParams;
import org.apache.commons.codec.binary.Base64;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
/**
 * 文档在线编辑
 *
 * @author scip开发平台组
 * @version V1.0.0
 * @copyright scip
 *
 */
@Api(tags = "文档在线预览编辑", value = "DocumentEdit")
@RestController
@RequestMapping("/DocumentEdit")
public class DocumentEditController {

    @Autowired
    private YozoApi yozoApi;

    /**
     * 上传本地文件
     * @param file
     * @return
     * @throws IOException
     */
    @PostMapping( value = "/uploadLocalFile", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ApiOperation("上传本地文件")
    public ActionResult yozoUploadLocalFile (@RequestPart("multipartFile") MultipartFile file) throws IOException {
        return  yozoApi.upload(file);
    }

    /**
     * 新建文件
     * @param fileName
     * @param templateType
     * @return
     */
    @GetMapping("/create")
    @ApiOperation("新建文件")
    public ActionResult newCreate (String fileName , String templateType) {
        return  yozoApi.newCreate(fileName,templateType);
    }

    /**
     * 删除文件版本
     * @param fileVersionId
     * @return
     */
    @GetMapping("/deleteVersion")
    @ApiOperation("删除文件版本")
    public ActionResult deleteVersion (String fileVersionId){
        return yozoApi.deleteVersion(fileVersionId);
    }

    /**
     * 批量删除文件版本
     * @param fileVersionIds
     * @return
     */
    @GetMapping("/batchDelete")
    @ApiOperation("批量删除文件版本")
    public ActionResult batchDelete (String[] fileVersionIds){
        return yozoApi.batchDelete(fileVersionIds);
    }

    /**
     * 在线编辑
     * @param fileVersionId
     * @return
     */
    @GetMapping("/onlineEditFile")
    @ApiOperation("在线编辑")
    public ActionResult onlineEditFile(String fileVersionId){
        return yozoApi.editFile(fileVersionId);
    }

    /**
     * 文档列表
     * @param pageModel
     * @return
     */
    @PostMapping("/documentList")
    @ApiOperation("文档列表")
    public ActionResult documentList(PaginationVO pageModel){
        return yozoApi.documentList(pageModel);
    }

    /**
     * 本地同步编辑过后的文件
     * @param fileVersionId
     * @return
     */
    @GetMapping("/updateFile")
    @ApiOperation("本地同步编辑过后的文件")
    public ActionResult updateFile( String fileVersionId){
        return yozoApi.updateFile(fileVersionId);
    }

    @GetMapping("/storageFilePreview")
    @ApiOperation("本地预览")
    public Object OnlinePreview (String filename, SuffixParams params, String previewType) throws UnsupportedEncodingException {
        String url;
        String fileName = filename.substring(0,filename.lastIndexOf("."));
        String suffix = filename.substring(filename.lastIndexOf(".")+1);
        if (previewType.equals(FilePreviewTypeEnum.YOZO_ONLINE_PREVIEW.getType())){
            url= YozoParams.scip_DOMAINS+"/api/extend/DocumentPreview/down/" + fileName+"/"+suffix;
        }else {
            url= YozoParams.scip_DOMAINS+"/api/extend/DocumentPreview/pointDown/" + fileName + "." + suffix;
            url= URLEncoder.encode(url,"utf-8");
        }
        YozoFileParams fileParams =new YozoFileParams();
        BeanUtils.copyProperties(params,fileParams);
        fileParams.setUrl(url);
        return this.previewType(previewType,fileParams);
    }

    /**
     * 选择预览方式 yozo:永中预览;  doc:kk文档预览;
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
        //加密
        byte[] sb = params.getUrl().getBytes();
        String s = new String(Base64.encodeBase64(sb));
        if (previewType.equals(FilePreviewTypeEnum.LOCAL_PREVIEW.getType())){
            String url =YozoParams.scip_DOMAINS +"/api/file/onlinePreview?url="+s;
            return ActionResult.success("success",url);
        }
        return ActionResult.fail("请选择正确的预览方式");
    }
}
