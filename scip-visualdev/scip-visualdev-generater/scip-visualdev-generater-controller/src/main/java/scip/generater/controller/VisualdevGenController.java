package scip.generater.controller;


import cn.scip.spring.file.storage.FileInfo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import scip.base.ActionResult;
import scip.base.model.DownloadCodeForm;
import scip.base.model.read.ReadListVO;
import scip.base.util.genUtil.ReadFile;
import scip.base.vo.DownloadVO;
import scip.base.vo.ListVO;
import scip.config.ConfigValueUtil;
import scip.constant.FileTypeConstant;
import scip.constant.MsgCode;
import scip.exception.DataException;
import scip.file.FileApi;
import scip.file.FileUploadApi;
import scip.generater.service.VisualdevGenService;
import scip.model.upload.UploadFileModel;
import scip.provider.file.FileUploadProvider;
import scip.util.*;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 可视化开发功能表
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Api(tags = "代码生成器", description = "VisualDevelopmentGen")
@RestController
@RequestMapping("/Generater")
public class VisualdevGenController {

    @Autowired
    private ConfigValueUtil configValueUtil;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private VisualdevGenService visualdevGenService;
    @DubboReference
    private FileUploadProvider fileUploadProvider;
    @Autowired
    private FileApi fileApi;
    @Autowired
    private FileUploadApi fileUploadApi;


    /**
     * 下载文件
     *
     * @return
     */
    @NoDataSourceBind()
    @ApiOperation("下载文件")
    @GetMapping("/DownloadVisCode")
    public void downloadCode() throws DataException {
        HttpServletRequest request = ServletUtil.getRequest();
        String reqJson = request.getParameter("encryption");
        String name = request.getParameter("name");
        String fileNameAll = DesUtil.aesDecode(reqJson);
        if (!StringUtil.isEmpty(fileNameAll)) {
            String token = fileNameAll.split("#")[0];
            if (TicketUtil.parseTicket(token) != null) {
                TicketUtil.deleteTicket(token);
                String fileName = fileNameAll.split("#")[1];
                String path = fileApi.getPath(FileTypeConstant.CODETEMP);
                //下载到本地
                byte[] bytes = fileUploadProvider.getInputStream(fileName, path);
                FileDownloadUtil.downloadFile(bytes, fileName, name);
//                fileUploadProvider.downToLocal(new UploadFileModel(path, FileTypeConstant.CODETEMP, fileName));
//                String zipFile = fileApi.getPath(FileTypeConstant.TEMPORARY) + fileName + ".zip";
//                if (FileUtil.fileIsExists(path)) {
//                    // 调用压缩方法
//                    FileUtil.toZip(zipFile, true, path);
//                    DownUtil.dowloadFile(zipFile, name + ".zip");
//                } else {
//                    throw new DataException("文件不存在");
//                }
            }else {
                throw new DataException("下载链接已失效");
            }
        }else {
            throw new DataException("下载链接已失效");
        }
    }

    @ApiOperation("获取命名空间")
    @GetMapping("/AreasName")
    public ActionResult getAreasName() {
        String areasName = configValueUtil.getCodeAreasName();
        List<String> areasNameList = new ArrayList(Arrays.asList(areasName.split(",")));
        return ActionResult.success(areasNameList);
    }

    @ApiOperation("下载代码")
    @PostMapping("/{id}/Actions/DownloadCode")
    @Transactional
    public ActionResult downloadCode(@PathVariable("id") String id, @RequestBody DownloadCodeForm downloadCodeForm) throws Exception {
        scip.base.vo.DownloadVO vo;
        String fileName = visualdevGenService.codeGengerate(id, downloadCodeForm);
        //上传
        String path = fileApi.getPath(FileTypeConstant.CODETEMP);
        String filePath = fileApi.getLocalBasePath() + path + fileName + ".zip";
        FileUtil.toZip(filePath, true, fileApi.getLocalBasePath() + path + fileName);
        // 删除源文件
        FileUtil.deleteFileAll(new File(fileApi.getLocalBasePath() + path + fileName));
        MultipartFile multipartFile = FileUtil.createFileItem(new File(XSSEscape.escapePath(filePath)));
        FileInfo fileInfo = fileUploadApi.uploadFile(multipartFile, path, fileName + ".zip");
        vo = DownloadVO.builder().name(fileInfo.getFilename()).url(UploaderUtil.uploaderVisualFile(fileInfo.getFilename()) + "&name=" + fileName + ".zip").build();
        if (vo == null) {
            return ActionResult.fail(MsgCode.FA006.get());
        }
        return ActionResult.success(vo);
    }


    /**
     * 输出移动开发模板
     *
     * @return
     */
    @ApiOperation("预览代码")
    @PostMapping("/{id}/Actions/CodePreview")
    public ActionResult codePreview(@PathVariable("id") String id, @RequestBody DownloadCodeForm downloadCodeForm) throws Exception {
        String fileName = visualdevGenService.codeGengerate(id, downloadCodeForm);
        List<ReadListVO> dataList = ReadFile.priviewCode(fileApi.getLocalBasePath() + fileApi.getPath(FileTypeConstant.CODETEMP) + fileName);
        if (dataList == null && dataList.size() == 0) {
            return ActionResult.fail("预览失败，数据不存在");
        }
        ListVO datas = new ListVO<>();
        datas.setList(dataList);
        return ActionResult.success(datas);
    }

    /**
     * App预览(后台APP表单设计)
     *
     * @return
     */
    @ApiOperation("App预览(后台APP表单设计)")
    @PostMapping("/App/Preview")
    public ActionResult appPreview(String data) {
        String id = RandomUtil.uuId();
        redisUtil.insert(id, data, 300);
        return ActionResult.success((Object) id);
    }

    /**
     * App预览(后台APP表单设计)
     *
     * @return
     */
    @ApiOperation("App预览查看")
    @GetMapping("/App/{id}/Preview")
    public ActionResult preview(@PathVariable("id") String id) {
        if (redisUtil.exists(id)) {
            Object object = redisUtil.getString(id);
            return ActionResult.success(object);
        } else {
            return ActionResult.fail("已失效");
        }
    }

}


