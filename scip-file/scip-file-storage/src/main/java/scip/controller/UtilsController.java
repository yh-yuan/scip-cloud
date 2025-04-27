package scip.controller;

import cn.scip.spring.file.storage.FileInfo;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.Cleanup;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.io.FileUtils;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import scip.base.ActionResult;
import scip.base.DictionaryDataApi;
import scip.base.entity.DictionaryDataEntity;
import scip.base.model.util.LanguageVO;
import scip.base.model.util.UploaderVO;
import scip.base.vo.DownloadVO;
import scip.base.vo.ListVO;
import scip.config.ConfigValueUtil;
import scip.config.LocalPathConfig;
import scip.constant.FileTypeConstant;
import scip.constant.MsgCode;
import scip.controller.file.FileExport;
import scip.entity.FileDetail;
import scip.exception.DataException;
import scip.file.FileApi;
import scip.file.FileUploadApi;
import scip.model.*;
import scip.provider.file.FileUploadProvider;
import scip.util.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.nio.channels.Channels;
import java.nio.channels.FileChannel;
import java.nio.channels.WritableByteChannel;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 通用控制器
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 */
@Api(tags = "公共", value = "file")
@RefreshScope
@RestController
public class UtilsController implements FileApi {

    @Autowired
    private ConfigValueUtil configValueUtil;
    @Autowired
    private LocalPathConfig localPathConfig;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private DictionaryDataApi dictionaryDataApi;

    @Autowired
    private FileExport fileExport;
    @Autowired
    private YozoUtils yozoUtils;

    @Value("${config.AppVersion:}")
    private String appVersion;

    @Value("${config.UpdateType:}")
    private String updateType;

    @Value("${config.WgetUrl:}")
    private String wgetUrl;

    @Value("${config.AndroidUrl:}")
    private String androidUrl;

    @Value("${config.IOSUrl:}")
    private String iosUrl;
    /**
     * 语言列表
     *
     * @return
     */
    @NoDataSourceBind
    @ApiOperation("语言列表")
    @GetMapping("/Language")
    public ActionResult getList() {
        String dictionaryTypeId = "dc6b2542d94b407cac61ec1d59592901";
        List<DictionaryDataEntity> list = dictionaryDataApi.getList(dictionaryTypeId);
        List<LanguageVO> language = JsonUtil.getJsonToList(list, LanguageVO.class);
        ListVO vo = new ListVO();
        vo.setList(language);
        return ActionResult.success(vo);
    }

    /**
     * 图形验证码
     *
     * @return
     */
    @NoDataSourceBind
    @ApiOperation("图形验证码")
    @GetMapping("/ImageCode/{timestamp}")
    public void imageCode(@PathVariable("timestamp") String timestamp) {
        DownUtil.downCode(null);
        redisUtil.insert(timestamp, ServletUtil.getSession().getAttribute(CodeUtil.RANDOMCODEKEY), 120);
    }

    /**
     * 上传文件/图片
     *
     * @return
     */
    @NoDataSourceBind
    @ApiOperation("上传文件/图片")
    @PostMapping(value = "/Uploader/{type}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ActionResult uploader(@PathVariable("type") String type, @RequestPart("file") MultipartFile file) throws IOException {
        String fileType = UpUtil.getFileType(file);
        //验证类型
        if (!OptimizeUtil.fileType(localPathConfig.getAllowUploadFileType(), fileType)) {
            return ActionResult.fail(MsgCode.FA017.get());
        }
        UploaderVO vo = uploaderVO(file, type);
        return ActionResult.success(vo);
    }

    /**
     * 获取下载文件链接
     *
     * @return
     */
    @Override
    @NoDataSourceBind
    @ApiOperation("获取下载文件链接")
    @GetMapping("/Download/{type}/{fileName}")
    public ActionResult downloadUrl(@PathVariable("type") String type, @PathVariable("fileName") String fileName) {
        type = XSSEscape.escape(type);
        fileName = XSSEscape.escape(fileName);
        boolean exists = FileUploadUtils.exists(type, fileName);
        if(!exists) {
            type = "file";
            exists = FileUploadUtils.exists(type, fileName);
        }
        if (exists) {
            scip.base.vo.DownloadVO vo = DownloadVO.builder().name(fileName).url(UploaderUtil.uploaderFile(fileName + "#" + type)).build();
            return ActionResult.success(vo);
        }
        return ActionResult.fail(MsgCode.FA018.get());
    }

    /**
     * 获取下载文件链接
     *
     * @return
     */
    @Override
    @NoDataSourceBind
    @ApiOperation("获取下载文件链接")
    @PostMapping("/DownloadFile")
    public ActionResult downloadFileUrl(@RequestBody FileParams fileParams) {
        String type = XSSEscape.escape(fileParams.getFolderName());
        String fileName = XSSEscape.escape(fileParams.getFileName());
        boolean exists = FileUploadUtils.exists(type, fileName);
        if (exists) {
            scip.base.vo.DownloadVO vo = DownloadVO.builder().name(fileName).url(UploaderUtil.uploaderFile(fileName + "#" + type)).build();
            return ActionResult.success(vo);
        }
        return ActionResult.fail(MsgCode.FA018.get());
    }


    /**
     * 下载文件链接
     *
     * @return
     */
    @NoDataSourceBind
    @ApiOperation("下载文件链接")
    @GetMapping("/Download")
    public void downloadFile() throws DataException {
        HttpServletRequest request = ServletUtil.getRequest();
        String reqJson = request.getParameter("encryption");
        String name = request.getParameter("name");
        String fileNameAll = DesUtil.aesDecode(reqJson);
        if (!StringUtil.isEmpty(fileNameAll)) {
            fileNameAll = fileNameAll.replaceAll("\n", "");
            String[] data = fileNameAll.split("#");
            String token = data.length > 0 ? data[0] : "";
            //验证token
            if (TicketUtil.parseTicket(token) != null) {
                TicketUtil.deleteTicket(token);
                String fileName = data.length > 1 ? data[1] : "";
                String type = data.length > 2 ? data[2] : "";
                //下载文件
                byte[] bytes = FileUploadUtils.downloadFileByte(getPath(type), fileName, false);
                FileDownloadUtil.downloadFile(bytes, fileName, name);
            } else {
                throw new DataException("下载链接已失效");
            }
        }
    }

    /**
     * 下载文件链接
     *
     * @return
     */
    @NoDataSourceBind
    @ApiOperation("下载模板文件链接")
    @GetMapping("/DownloadModel")
    public void downloadModel() {
        HttpServletRequest request = ServletUtil.getRequest();
        String reqJson = request.getParameter("encryption");
        String fileNameAll = DesUtil.aesDecode(reqJson);
        if (!StringUtil.isEmpty(fileNameAll)) {
            String token = fileNameAll.split("#")[0];
            if (TicketUtil.parseTicket(token) != null) {
                TicketUtil.deleteTicket(token);
                String fileName = fileNameAll.split("#")[1];
                String filePath = FilePathUtil.getFilePath(FileTypeConstant.TEMPLATEFILE);
                //下载文件
                byte[] bytes = FileUploadUtils.downloadFileByte(filePath, fileName, true);
                FileDownloadUtil.downloadFile(bytes, fileName, null);
            } else {
                throw new RuntimeException("下载链接已失效");
            }
        } else {
            throw new RuntimeException("下载链接已失效");
        }
    }


    /**
     * 获取图片
     *
     * @param fileName
     * @param type
     * @return
     */
    @NoDataSourceBind
    @ApiOperation("获取图片")
    @GetMapping("/Image/{type}/{fileName}")
    public void downLoadImg(@PathVariable("type") String type, @PathVariable("fileName") String fileName) {
        String filePath = FilePathUtil.getFilePath(type.toLowerCase());
//        if ("im".equalsIgnoreCase(type)) {
//            type = "imfile";
//        }
//        else if (FileTypeEnum.ANNEXPIC.equalsIgnoreCase(type)) {
//            type = FileTypeEnum.ANNEX;
//        }
        // 下载文件
        byte[] bytes = FileUploadUtils.downloadFileByte(filePath, fileName, false);
        FileDownloadUtil.flushImage(bytes);
    }

    @NoDataSourceBind
    @ApiOperation("获取图片")
    @GetMapping("/Imageyw/{filePath}/{fileName}")
    public void downLoadImgYW(@PathVariable("filePath") String filePath, @PathVariable("fileName") String fileName) {


        String newPath = filePath.replace("_", "/") + "/";
        // 下载文件
        byte[] bytes = FileUploadUtils.downloadFileByte(newPath, fileName, false);
        FileDownloadUtil.flushImage(bytes);
    }


    /**
     * 获取IM聊天图片
     * 注意 后缀名前端故意把 .替换@
     *
     * @param fileName
     * @return
     */
    @NoDataSourceBind
    @ApiOperation("获取IM聊天图片")
    @GetMapping("/IMImage/{fileName}")
    public void imImage(@PathVariable("fileName") String fileName) {
        byte[] bytes = FileUploadUtils.downloadFileByte(getPath(FileTypeConstant.IM), fileName, false);
        FileDownloadUtil.flushImage(bytes);
    }

    /**
     * 获取IM聊天语音
     * 注意 后缀名前端故意把 .替换@
     *
     * @param fileName
     * @return
     */
    @NoDataSourceBind
    @ApiOperation("获取IM聊天语音")
    @GetMapping("/IMVoice/{fileName}")
    public void imVoice(@PathVariable("fileName") String fileName) {
        fileName = fileName.replaceAll("@", ".");
        byte[] bytes = FileUploadUtils.downloadFileByte(getPath(FileTypeConstant.IM), fileName, false);
        FileDownloadUtil.flushImage(bytes);
    }

    /**
     * app启动获取信息
     *
     * @param appName
     * @return
     */
    @NoDataSourceBind
    @ApiOperation("app启动获取信息")
    @GetMapping("/AppStartInfo/{appName}")
    public ActionResult getAppStartInfo(@PathVariable("appName") String appName) {
        appName = XSSEscape.escape(appName);
        JSONObject object = new JSONObject();
        object.put("AppVersion", appVersion);
        object.put("updateType", updateType);
        object.put("wgetUrl", wgetUrl);
        object.put("androidUrl", androidUrl);
        object.put("iosUrl", iosUrl);
        object.put("AppUpdateContent", configValueUtil.getAppUpdateContent());
        return ActionResult.success(object);
    }

    /**
     * 大屏图片下载
     *
     * @param type
     * @param fileName
     */
    @NoDataSourceBind
    @ApiOperation("获取图片")
    @GetMapping("/VisusalImg/{bivisualpath}/{type}/{fileName}")
    public void downVisusalImg(@PathVariable("type") String type, @PathVariable("bivisualpath") String bivisualpath, @PathVariable("fileName") String fileName) {
        fileName = XSSEscape.escape(fileName);
        byte[] bytes = FileUploadUtils.downloadFileByte(getPath(FileTypeConstant.BIVISUALPATH) + type + "/", fileName, false);
        FileDownloadUtil.flushImage(bytes);
    }

    @ApiOperation("分片上传获取")
    @GetMapping("/chunk")
    public ActionResult checkChunk(Chunk chunk) {
        String type = chunk.getExtension();
        if (!OptimizeUtil.fileType(localPathConfig.getAllowUploadFileType(), type)) {
            return ActionResult.fail(MsgCode.FA017.get());
        }
        String identifier = chunk.getIdentifier();
        String path = getPath(FileTypeConstant.TEMPORARY);
        String filePath = XSSEscape.escapePath(path + identifier);
        List<File> chunkFiles = FileUtil.getFile(new File(FileUploadUtils.getLocalBasePath() + filePath));
        List<Integer> existsChunk = chunkFiles.stream().filter(f -> {
            if (f.getName().endsWith(".tmp")) {
                FileUtils.deleteQuietly(f);
                return false;
            } else {
                return true;
            }
        }).map(f -> Integer.parseInt(f.getName().replace(chunk.getIdentifier().concat("-"), ""))).collect(Collectors.toList());
        ChunkRes chunkRes = ChunkRes.builder().merge(chunk.getTotalChunks().equals(existsChunk.size())).chunkNumbers(existsChunk).build();
        return ActionResult.success(chunkRes);
    }


    @ApiOperation("分片上传附件")
    @PostMapping("/chunk")
    public ActionResult upload(Chunk chunk, @RequestParam("file") MultipartFile file) {
        String type = chunk.getExtension();
        if (!OptimizeUtil.fileType(localPathConfig.getAllowUploadFileType(), type)) {
            return ActionResult.fail("上传失败，文件格式不允许上传");
        }
        ChunkRes chunkRes = ChunkRes.builder().build();
        chunkRes.setMerge(false);
        File chunkFile = null;
        File chunkTmpFile = null;
        try {
            String filePath = FileUploadUtils.getLocalBasePath() + getPath(FileTypeConstant.TEMPORARY);
            Integer chunkNumber = chunk.getChunkNumber();
            String identifier = chunk.getIdentifier();
            String chunkTempPath = filePath + identifier;
            File path = new File(chunkTempPath);
            if (!path.exists()) {
                path.mkdirs();
            }
            String chunkName = identifier.concat("-") + chunkNumber;
            String chunkTmpName = chunkName.concat(".tmp");
            chunkFile = new File(chunkTempPath, chunkName);
            chunkTmpFile = new File(chunkTempPath, chunkTmpName);
            if (chunkFile.exists() && chunkFile.length() == chunk.getCurrentChunkSize()) {
                System.out.println("该分块已经上传：" + chunkFile.getName());
            } else {
                @Cleanup InputStream inputStream = file.getInputStream();
                FileUtils.copyInputStreamToFile(inputStream, chunkTmpFile);
                chunkTmpFile.renameTo(chunkFile);
            }
            chunkRes.setMerge(chunk.getChunkNumber().equals(chunk.getTotalChunks()));
        } catch (Exception e) {
            try {
                FileUtils.deleteQuietly(chunkTmpFile);
                FileUtils.deleteQuietly(chunkFile);
            } catch (Exception ee) {
                e.printStackTrace();
            }
            System.out.println("上传异常：" + e);
            return ActionResult.fail("上传异常");
        }
        return ActionResult.success(chunkRes);
    }

    @ApiOperation("分片组装")
    @PostMapping("/merge")
    public ActionResult merge(MergeChunkDto mergeChunkDto) {
        String identifier = mergeChunkDto.getIdentifier();
        String path = FileUploadUtils.getLocalBasePath() + getPath(FileTypeConstant.TEMPORARY);
        String filePath = XSSEscape.escapePath(path + identifier);
        String uuid = RandomUtil.uuId();
        String partFile = XSSEscape.escapePath(path + uuid + "." + mergeChunkDto.getExtension());
        UploaderVO vo = UploaderVO.builder().build();
        try {
            List<File> mergeFileList = FileUtil.getFile(new File(filePath));
            @Cleanup FileOutputStream destTempfos = new FileOutputStream(partFile, true);
            for (int i = 0; i < mergeFileList.size(); i++) {
                String chunkName = identifier.concat("-") + (i + 1);
                File files = new File(filePath, chunkName);
                if (files.exists()) {
                    FileUtils.copyFile(files, destTempfos);
                }
            }
            File partFiles = new File(partFile);
            if (partFiles.exists()) {
                MultipartFile multipartFile = FileUtil.createFileItem(partFiles);
                String type = mergeChunkDto.getType();
                vo = mergeUploaderVO(multipartFile, type);
                FileUtil.deleteTmp(multipartFile);
            }
        } catch (Exception e) {
            System.out.println("合并分片失败:" + e);
        } finally {
            FileUtils.deleteQuietly(new File(filePath));
            FileUtils.deleteQuietly(new File(partFile));
        }
        return ActionResult.success(vo);
    }

    //----------------------

    /**
     * 通过type获取路径
     *
     * @param type 类型
     * @return
     */
    @Override
    @NoDataSourceBind()
    @GetMapping("/getPath/{type}")
    public String getPath(@PathVariable("type") String type) {
        return FilePathUtil.getFilePath(type);
    }

    /**
     * 导出
     *
     * @param exportModel
     * @return
     */
    @Override
    @NoDataSourceBind
    @PostMapping("/export")
    public scip.base.vo.DownloadVO exportFile(@RequestBody ExportModel exportModel) {
        scip.base.vo.DownloadVO downloadVO = fileExport.exportFile(exportModel.getClazz(), exportModel.getFilePath(), exportModel.getId(), exportModel.getFileName(), exportModel.getTableName());
        return downloadVO;
    }

    /**
     * 获取代码生成器默认保存路径
     *
     * @return
     */
    @Override
    @NoDataSourceBind()
    @GetMapping("/getLocalBasePath")
    public String getLocalBasePath() {
        return FileUploadUtils.getLocalBasePath();
    }

    @Override
    @GetMapping("/fileExists")
    public Boolean fileExists(@RequestParam("type") String type, @RequestParam("fileName") String fileName) {
        return FileUploadUtils.exists(type, fileName);
    }

    @Override
    @ApiOperation("预览文件")
    @GetMapping("/Uploader/Preview")
    public ActionResult preview(PreviewParams previewParams) {
        //读取允许文件预览类型
        String allowPreviewType = localPathConfig.getAllowPreviewFileType();
        String[] fileType = allowPreviewType.split(",");

        String fileName = XSSEscape.escape(previewParams.getFileName());

        //文件预览类型检验
        String docType = fileName.substring(fileName.lastIndexOf(".") + 1);
        String s = Arrays.asList(fileType).stream().filter(type -> type.equalsIgnoreCase(docType)).findFirst().orElse(null);

        if (StringUtil.isEmpty(s)) {
            return ActionResult.fail("预览失败,请检查文件类型是否规范");
        }

        //解析文件url 获取类型
        String type = null;

        String fileNameAll = previewParams.getFileDownloadUrl();
        if (!StringUtil.isEmpty(fileNameAll)) {
            String[] data = fileNameAll.split("/");
            if (data[2].equals("scipcor")) {
                type = data[3];
            } else {
                type = data.length > 4 ? data[4] : "";
            }
        }
//        type = getPath(FileTypeConstant.ANNEXPIC);
        String url;
        //文件预览策略
        if ("yozo".equals(localPathConfig.getPreviewType())) {
            if (StringUtil.isEmpty(previewParams.getFileVersionId())) {
                return ActionResult.fail("预览失败,请重新上传文件");
            }

            String fileVersionId = XSSEscape.escape(previewParams.getFileVersionId());

            //获取签名
            Map<String, String[]> parameter = new HashMap<String, String[]>();
            parameter.put("appId", new String[]{YozoParams.APP_ID});
            parameter.put("fileVersionId", new String[]{fileVersionId});
            String sign = yozoUtils.generateSign(YozoParams.APP_ID, YozoParams.APP_KEY, parameter).getData();
            url = "http://eic.yozocloud.cn/api/view/file?fileVersionId=" + fileVersionId + "&appId=" + YozoParams.APP_ID + "&sign=" + sign;
        } else {
            if (FileUploadUtils.getDefaultPlatform().startsWith("local-plus")) {
                url = YozoParams.scip_DOMAINS + "/api/file/filedownload/" + type + "/" + previewParams.getFileName();
            } else {
                //图像格式
                if ("pdf,jpg,gif,png,bmp,jpeg,docx".contains(docType)) {
                    String filePath = FilePathUtil.getFilePath(type) + fileName;
                    boolean b = FileUtil.fileIsFile(filePath);
                    if (!b) {
                        FileUploadUtils.downLocal(FilePathUtil.getFilePath(type), FileUploadUtils.getLocalBasePath() + FilePathUtil.getFilePath(type), fileName);
                    }
                    //url = YozoParams.scip_DOMAINS + "/api/file/filedownload/" + type + "/" + previewParams.getFileName();
                    //url =   localPathConfig.getMinioUrl()+url;
                    url = YozoParams.scip_DOMAINS + "/api/file/filedownload/" + type + "/" + previewParams.getFileName();

                } else {
                    FileDetail fileDetail = FileUploadUtils.getFileDetail(FilePathUtil.getFilePath(type), fileName, false);
                    url = FileUploadUtils.getDomain() + FileUploadUtils.getBucketName() + fileDetail.getPath() + fileDetail.getFilename();
                    url = localPathConfig.getMinioUrl() + url;
                }
            }
            //encode编码
            String fileUrl = Base64.encodeBase64String(url.getBytes());
            url = localPathConfig.getKkFileUrl() + "onlinePreview?url=" + fileUrl;
        }
        return ActionResult.success(MsgCode.SU000.get(), url);
    }

    @NoDataSourceBind
    @ApiOperation("kk本地文件预览")
    @GetMapping("/filedownload/{type}/{fileName}")
    public void filedownload(@PathVariable("type") String type, @PathVariable("fileName") String fileName, HttpServletResponse response) {
        String filePath = FileUploadUtils.getLocalBasePath() + FilePathUtil.getFilePath(type) + fileName;
        OutputStream os = null;
        //本地取对应文件
        File file = new File(filePath);
        try {
            os = response.getOutputStream();
            String contentType = Files.probeContentType(Paths.get(file.getAbsolutePath()));
            response.setHeader("Content-Type", contentType);
            response.setHeader("Content-Dispostion", "attachment;filename=" + new String(file.getName().getBytes("utf-8"), "ISO8859-1"));
            FileInputStream fileInputStream = new FileInputStream(file);

            WritableByteChannel writableByteChannel = Channels.newChannel(os);

            FileChannel channel = fileInputStream.getChannel();
            channel.transferTo(0, channel.size(), writableByteChannel);
            channel.close();
            os.flush();
            writableByteChannel.close();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                if (os != null) {
                    os.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 封装上传附件
     *
     * @param file
     * @param type
     * @return
     * @throws IOException
     */
    private UploaderVO uploaderVO(MultipartFile file, String type) throws IOException {
        String orgFileName = file.getOriginalFilename();
        String fileType = UpUtil.getFileType(file);
        String fileName = DateUtil.dateNow("yyyyMMdd") + "_" + RandomUtil.uuId() + "." + fileType;
        if ("mail".equals(type)) {
            type = "temporary";
        }
        String filePath = FilePathUtil.getFilePath(type.toLowerCase());
        UploaderVO vo = UploaderVO.builder().fileSize(file.getSize()).fileExtension(fileType).build();
        FileInfo fileInfo = FileUploadUtils.uploadFile(file, filePath, fileName);
        fileName = fileInfo.getFilename();
        vo.setName(orgFileName);
        if ("useravatar".equalsIgnoreCase(type)) {
            vo.setUrl(UploaderUtil.uploaderImg(fileName));
        } else if ("annex".equalsIgnoreCase(type)) {
            vo.setUrl(UploaderUtil.uploaderImg("/api/file/Image/annex/", fileName));
        } else if ("annexpic".equalsIgnoreCase(type)) {
            vo.setUrl(UploaderUtil.uploaderImg("/api/file/Image/annexpic/", fileName));
        } else {
            vo.setUrl(UploaderUtil.uploaderImg("/api/file/Image/" + type.toLowerCase() + "/", fileName));
        }

        //上传到永中
        if ("yozo".equals(localPathConfig.getAllowPreviewFileType())) {
            try {
                @Cleanup InputStream inputStream = file.getInputStream();
                String s = yozoUtils.uploadFileInPreview(inputStream, orgFileName);
                Map<String, Object> map = JsonUtil.stringToMap(s);
                if ("操作成功".equals(map.get("message"))) {
                    Map<String, Object> dataMap = JsonUtil.stringToMap(String.valueOf(map.get("data")));
                    String verId = String.valueOf(dataMap.get("fileVersionId"));
                    vo.setFileVersionId(verId);
                }
            } catch (Exception e) {
                System.out.println("上传到永中失败");
                e.printStackTrace();
            }
        }
        return vo;
    }

    /**
     * 封装上传附件
     *
     * @param file
     * @param type
     * @return
     * @throws IOException
     */
    private UploaderVO mergeUploaderVO(MultipartFile file, String type) throws IOException {
        String orgFileName = file.getOriginalFilename();
        String fileType = UpUtil.getFileType(file);
        String fileName = DateUtil.dateNow("yyyyMMdd") + "_" + RandomUtil.uuId() + "." + fileType;
        if ("mail".equals(type)) {
            type = "temporary";
        }
        String filePath = FilePathUtil.getFilePath(type.toLowerCase());
        UploaderVO vo = UploaderVO.builder().fileSize(file.getSize()).fileExtension(fileType).build();
        FileInfo fileInfo = FileUploadUtils.uploadFile(file, filePath, fileName);
        fileName = fileInfo.getFilename();
        vo.setName(fileName);
        if ("useravatar".equalsIgnoreCase(type)) {
            vo.setUrl(UploaderUtil.uploaderImg(fileName));
        } else if ("annex".equalsIgnoreCase(type)) {
            vo.setUrl(UploaderUtil.uploaderImg("/api/file/Image/annex/", fileName));
        } else if ("annexpic".equalsIgnoreCase(type)) {
            vo.setUrl(UploaderUtil.uploaderImg("/api/file/Image/annexpic/", fileName));
        } else {
            vo.setUrl(UploaderUtil.uploaderImg("/api/file/Image/" + type.toLowerCase() + "/", fileName));
        }

        //上传到永中
        if ("yozo".equals(localPathConfig.getAllowPreviewFileType())) {
            try {
                @Cleanup InputStream inputStream = file.getInputStream();
                String s = yozoUtils.uploadFileInPreview(inputStream, orgFileName);
                Map<String, Object> map = JsonUtil.stringToMap(s);
                if ("操作成功".equals(map.get("message"))) {
                    Map<String, Object> dataMap = JsonUtil.stringToMap(String.valueOf(map.get("data")));
                    String verId = String.valueOf(dataMap.get("fileVersionId"));
                    vo.setFileVersionId(verId);
                }
            } catch (Exception e) {
                System.out.println("上传到永中失败");
                e.printStackTrace();
            }
        }
        return vo;
    }

}
