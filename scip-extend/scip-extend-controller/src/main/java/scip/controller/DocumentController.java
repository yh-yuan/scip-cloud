package scip.controller;

import cn.scip.spring.file.storage.FileInfo;
import com.alibaba.druid.util.StringUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import scip.base.ActionResult;
import scip.base.Page;
import scip.base.UserInfo;
import scip.base.vo.DownloadVO;
import scip.base.vo.ListVO;
import scip.constant.MsgCode;
import scip.constant.FileTypeConstant;
import scip.model.entity.DocumentEntity;
import scip.model.entity.DocumentShareEntity;
import scip.exception.DataException;
import scip.file.FileApi;
import scip.file.FileUploadApi;
import scip.model.MergeChunkDto;
import scip.model.document.*;
import scip.permission.UserApi;
import scip.permission.entity.UserEntity;
import scip.provider.file.FileUploadProvider;
import scip.service.DocumentService;
import scip.util.*;
import scip.util.treeutil.SumTree;
import scip.util.treeutil.TreeDotUtils;
import lombok.Cleanup;
import org.apache.commons.io.FileUtils;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 文档管理
 *
 * @author scip开发平台组
 * @version V1.0.0
 * @copyright scip
 *
 */
@Api(tags = "知识管理", value = "Document")
@RestController
@RequestMapping("/Document")
public class DocumentController {

    @Autowired
    private DocumentService documentService;
    @Autowired
    private FileApi fileApi;
    @Autowired
    private UserApi usersApi;
    @Autowired
    private UserProvider userProvider;
    @DubboReference
    private FileUploadProvider fileUploadProvider;
    @Autowired
    private FileUploadApi fileUploadApi;


    /**
     * 信息
     *
     * @param id 主键值
     * @return
     */
    @ApiOperation("获取文件/文件夹信息")
    @GetMapping("/{id}")
    public ActionResult info(@PathVariable("id") String id) throws DataException {
        DocumentEntity entity = documentService.getInfo(id);
        DocumentInfoVO vo = JsonUtil.getJsonToBeanEx(entity, DocumentInfoVO.class);
        //截取后缀
        String[] fullName = vo.getFullName().split("\\.");
        if (fullName.length > 1) {
            String fullNames = "";
            for (int i = 0; i < fullName.length - 1; i++) {
                if (i > 0) {
                    fullNames += "." + fullName[i];
                } else {
                    fullNames += fullName[i];
                }
            }
            vo.setFullName(fullNames);
        }
        return ActionResult.success(vo);
    }

    /**
     * 新建
     *
     * @param documentCrForm 实体对象
     * @return
     */
    @ApiOperation("添加文件夹")
    @PostMapping
    public ActionResult create(@RequestBody @Valid DocumentCrForm documentCrForm) {
        DocumentEntity entity = JsonUtil.getJsonToBean(documentCrForm, DocumentEntity.class);
        if (documentService.isExistByFullName(documentCrForm.getFullName(), entity.getId(), documentCrForm.getParentId())) {
            return ActionResult.fail("文件夹名称不能重复");
        }
        documentService.create(entity);
        return ActionResult.success("新建成功");
    }

    /**
     * 更新
     *
     * @param id             主键值
     * @param documentUpForm 实体对象
     * @return
     */
    @ApiOperation("修改文件名/文件夹名")
    @PostMapping("/Update/{id}")
    public ActionResult update(@PathVariable("id") String id, @RequestBody @Valid DocumentUpForm documentUpForm) {
        DocumentEntity entity = JsonUtil.getJsonToBean(documentUpForm, DocumentEntity.class);
        if (documentService.isExistByFullName(documentUpForm.getFullName(), id, documentUpForm.getParentId())) {
            return ActionResult.fail("文件夹名称不能重复");
        }
        DocumentEntity info = documentService.getInfo(id);
        //获取后缀名
        String[] fullName = info.getFullName().split("\\.");
        if (fullName.length > 1) {
            entity.setFullName(entity.getFullName() + "." + fullName[fullName.length - 1]);
        }
        boolean flag = documentService.update(id, entity);
        if (flag == false) {
            return ActionResult.fail("更新失败，数据不存在");
        }
        return ActionResult.success("更新成功");
    }

    /**
     * 删除
     *
     * @param id 主键值
     * @return
     */
    @ApiOperation("删除知识管理")
    @GetMapping("/Delete/{id}")
    public ActionResult delete(@PathVariable("id") String id) {
        DocumentEntity entity = documentService.getInfo(id);
        if (entity != null) {
            List<DocumentEntity> allList = documentService.getAllList(entity.getId());
            if (allList.size() > 0) {
                return ActionResult.fail("删除失败，该文件夹存在数据");
            }
            documentService.delete(entity);
            return ActionResult.success("删除成功");
        }
        return ActionResult.fail("删除失败，数据不存在");
    }

    /**
     * 列表（文件夹树）
     *
     * @return
     */
    @ApiOperation("获取知识管理列表（文件夹树）")
    @GetMapping("/FolderTree/{id}")
    public ActionResult folderTree(@PathVariable("id") String id) {
        List<DocumentEntity> data = documentService.getFolderList();
        if (!"0".equals(id)) {
            data.remove(documentService.getInfo(id));;
        }
        List<DocumentFolderTreeModel> treeList = new ArrayList<>();
        DocumentFolderTreeModel model = new DocumentFolderTreeModel();
        model.setId("-1");
        model.setFullName("全部文档");
        model.setParentId("0");
        model.setIcon("0");
        treeList.add(model);
        for (DocumentEntity entity : data) {
            DocumentFolderTreeModel treeModel = new DocumentFolderTreeModel();
            treeModel.setId(entity.getId());
            treeModel.setFullName(entity.getFullName());
            treeModel.setParentId(entity.getParentId());
            treeModel.setIcon("fa fa-folder");
            treeList.add(treeModel);
        }
        List<SumTree<DocumentFolderTreeModel>> trees = TreeDotUtils.convertListToTreeDotFilter(treeList);
        List<DocumentFolderTreeVO> listVO = JsonUtil.getJsonToList(trees, DocumentFolderTreeVO.class);
        ListVO vo = new ListVO();
        vo.setList(listVO);
        return ActionResult.success(vo);
    }

    /**
     * 列表（全部文档）
     *
     * @param page
     * @return
     */
    @ApiOperation("获取知识管理列表（全部文档）")
    @GetMapping
    public ActionResult allList(PageDocument page) {
        List<DocumentEntity> data = documentService.getAllList(page.getParentId());
        if (!StringUtils.isEmpty(page.getKeyword())) {
            data = data.stream().filter(t -> t.getFullName().contains(page.getKeyword())).collect(Collectors.toList());
        }
        List<DocumentListVO> list = JsonUtil.getJsonToList(data, DocumentListVO.class);
        ListVO vo = new ListVO();
        vo.setList(list);
        return ActionResult.success(vo);
    }

    /**
     * 列表（我的分享）
     *
     * @param page
     * @return
     */
    @ApiOperation("知识管理（我的共享列表）")
    @GetMapping("/Share")
    public ActionResult shareOutList(Page page) {
        List<DocumentEntity> data = documentService.getShareOutList();
        if (!StringUtils.isEmpty(page.getKeyword())) {
            data = data.stream().filter(t -> t.getFullName().contains(page.getKeyword())).collect(Collectors.toList());
        }
        ListVO vo = new ListVO();
        vo.setList(data);
        return ActionResult.success(vo);
    }

    /**
     * 列表（共享给我）
     *
     * @param page
     * @return
     */
    @ApiOperation("获取知识管理列表（共享给我）")
    @GetMapping("/ShareTome")
    public ActionResult shareTomeList(Page page) {
        List<DocumentEntity> list = documentService.getShareTomeList();
        if (!StringUtil.isEmpty(page.getKeyword())) {
            list = list.stream().filter(t -> t.getFullName().contains(page.getKeyword())).collect(Collectors.toList());
        }
        List<String> userId = list.stream().map(t -> t.getCreatorUserId()).collect(Collectors.toList());
        List<UserEntity> userName = usersApi.getUserName(userId);
        for (DocumentEntity entity : list) {
            UserEntity userEntity = userName.stream().filter(t -> t.getId().equals(entity.getCreatorUserId())).findFirst().orElse(null);
            entity.setCreatorUserId(userEntity != null ? userEntity.getRealName() + "/" + userEntity.getAccount() : "");
        }
        List<DocumentStomeListVO> vos = JsonUtil.getJsonToList(list, DocumentStomeListVO.class);
        ListVO vo = new ListVO();
        vo.setList(vos);
        return ActionResult.success(vo);
    }

    /**
     * 列表（回收站）
     *
     * @param page
     * @return
     */
    @ApiOperation("获取知识管理列表（回收站）")
    @GetMapping("/Trash")
    public ActionResult trashList(Page page) {
        List<DocumentEntity> data = documentService.getTrashList();
        if (!StringUtils.isEmpty(page.getKeyword())) {
            data = data.stream().filter(t -> t.getFullName().contains(page.getKeyword())).collect(Collectors.toList());
        }
        ListVO vo = new ListVO();
        vo.setList(data);
        return ActionResult.success(vo);
    }

    /**
     * 列表（共享人员）
     *
     * @param documentId 文档主键
     * @return
     */
    @ApiOperation("获取知识管理列表（共享人员）")
    @GetMapping("/ShareUser/{documentId}")
    public ActionResult shareUserList(@PathVariable("documentId") String documentId) {
        List<DocumentShareEntity> data = documentService.getShareUserList(documentId);
        List<DocumentSuserListVO> list = JsonUtil.getJsonToList(data, DocumentSuserListVO.class);
        ListVO vo = new ListVO();
        vo.setList(list);
        return ActionResult.success(vo);
    }


    /**
     * 上传文件
     *
     * @return
     */
    @ApiOperation("知识管理上传文件")
    @PostMapping("/Uploader")
    public ActionResult uploader(DocumentUploader documentUploader) throws DataException {
        String fileName = documentUploader.getFile().getOriginalFilename();
        List<DocumentEntity> data = documentService.getAllList(documentUploader.getParentId());
        String finalFileName = fileName;
        data = data.stream().filter(t -> finalFileName.equals(t.getFullName())).collect(Collectors.toList());
        if (data.size() > 0) {
            fileName = DateUtil.getNow("+8") + "-" + fileName;
        }
        String fileType = UpUtil.getFileType(documentUploader.getFile());
        String name = RandomUtil.uuId();
        //验证类型
        if (!OptimizeUtil.fileType(fileApi.getPath(FileTypeConstant.ALLOWUPLOADFILETYPE), fileType)) {
            return ActionResult.fail("上传失败，文件格式不允许上传");
        }
        //上传文件
        FileInfo fileInfo = fileUploadApi.uploadFile(documentUploader.getFile(), fileApi.getPath(FileTypeConstant.DOCUMENT), name + "." + fileType);
        DocumentEntity entity = new DocumentEntity();
        entity.setType(1);
        entity.setFullName(fileInfo.getFilename());
        entity.setParentId(documentUploader.getParentId());
        entity.setFileExtension(fileType);
        entity.setFilePath(name + "." + fileType);
        entity.setFileSize(String.valueOf(documentUploader.getFile().getSize()));
        entity.setDeleteMark(0);
        documentService.create(entity);
        return ActionResult.success("上传成功");
    }

    @ApiOperation("分片组装")
    @PostMapping("/merge")
    public ActionResult merge(MergeChunkDto mergeChunkDto) {
        String identifier = mergeChunkDto.getIdentifier();
        String path = fileApi.getLocalBasePath() + fileApi.getPath(FileTypeConstant.TEMPORARY);
        String filePath = XSSEscape.escapePath(path + identifier);
        String partFile = XSSEscape.escapePath(path +mergeChunkDto.getFileName());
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
                uploaderVO(multipartFile, mergeChunkDto.getParentId());
                FileUtil.deleteTmp(multipartFile);
            }
        } catch (Exception e) {
            System.out.println("合并分片失败:" + e);
        }finally {
            FileUtils.deleteQuietly(new File(filePath));
            FileUtils.deleteQuietly(new File(partFile));
        }
        return ActionResult.success(MsgCode.SU015.get());
    }

    /**
     * 合并文件
     *
     * @param guid
     * @return
     */
    /*@ApiOperation("（未找到）知识管理合并文件")
    @PostMapping("/Merge/{guid}")
    public ActionResult Merge(@PathVariable("guid") String guid, String fileName, String folderId) {
        //临时文件
        String temp = configValueUtil.getTemporaryFilePath() + guid;
        File file = new File(scip.util.XSSEscape.escapePath(temp));
        //保存文件
        UserInfo userInfo = userProvider.get();
        String userId = userInfo.getUserId();
        String tenantId = userInfo.getTenantId();
        String time = DateTimeFormatter.ofPattern("yyyyMMdd").format(LocalDateTime.now());
        String path = configValueUtil.getDocumentFilePath() + "\\" + tenantId + "\\" + userId + "\\" + time;
        String fileType = "";
        String name = RandomUtil.uuId();
        File partFile = null;
        try {
            if (file.isDirectory()) {
                File[] files = file.listFiles();
                if (files != null && files.length > 0) {
                    fileType = fileName.substring(fileName.lastIndexOf(".") + 1, fileName.length());
                    partFile = new File(scip.util.XSSEscape.escapePath(path));
                    if (!partFile.exists()) {
                        partFile.mkdirs();
                    }
                    partFile = new File(path + "\\" + name + "." + fileType);
                    for (int i = 0; i < files.length; i++) {
                        File s = new File(temp, i + ".part");
                        FileOutputStream destTempfos = new FileOutputStream(partFile, true);
                        FileUtils.copyFile(s, destTempfos);
                        destTempfos.close();
                    }
                    FileUtils.deleteDirectory(file);
                }
            }
            DocumentEntity entity = new DocumentEntity();
            entity.setFType(1);
            entity.setFParentId(folderId);
            entity.setFFullName(fileName);
            entity.setFFileExtension(fileType);
            entity.setFFilePath(tenantId + "\\" + userId + "\\" + time + "\\" + name + "." + fileType);
            entity.setFFileSize(String.valueOf(partFile.length()));
            entity.setFDeleteMark(0);
            documentService.create(entity);
            return ActionResult.success("合并成功");
        } catch (Exception e) {
            try {
                FileUtils.deleteDirectory(file);
            } catch (Exception e1) {
                System.out.println(e1.getMessage());
            }
            System.out.println(e.getMessage());
            return ActionResult.fail("上传失败");
        }
    }*/

    /**
     * 下载文件
     *
     * @param id 主键值
     * @return
     */
    @ApiOperation("获取下载文件链接")
    @PostMapping("/Download/{id}")
    public ActionResult download(@PathVariable("id") String id) {
        UserInfo userInfo = userProvider.get();
        DocumentEntity entity = documentService.getInfo(id);
        if (entity != null) {
            String name = entity.getFilePath();
            String fileName = name + "#" + "document#" + entity.getFullName() + "." + entity.getFileExtension();
            DownloadVO vo = DownloadVO.builder().name(entity.getFullName()).url(UploaderUtil.uploaderFile(fileName)).build();
            return ActionResult.success(vo);
        }
        return ActionResult.fail(MsgCode.FA018.get());
    }

    /**
     * 回收站（彻底删除）
     *
     * @param id 主键值
     * @return
     */
    @ApiOperation("回收站（彻底删除）")
    @GetMapping("/Trash/Delete/{id}")
    public ActionResult trashdelete(@PathVariable("id") String id) {
        documentService.trashdelete(id);
        return ActionResult.success("删除成功");
    }

    /**
     * 回收站（还原文件）
     *
     * @param id 主键值
     * @return
     */
    @ApiOperation("回收站（还原文件）")
    @PostMapping("/Trash/{id}/Actions/Recovery")
    public ActionResult trashRecovery(@PathVariable("id") String id) {
        DocumentEntity entity = documentService.getInfo(id);
        if (entity == null) {
            return ActionResult.fail("操作失败，原文件不存在");
        }
        if (!"0".equals(entity.getParentId())) {
            DocumentEntity info = documentService.getInfo(entity.getParentId());
            if (info == null) {
                return ActionResult.fail("操作失败，原文件不存在");
            }
            if (info.getDeleteMark() == 1) {
                return ActionResult.fail("找不到父级");
            }
        }
        boolean flag = documentService.trashRecovery(id);
        if (!flag) {
            return ActionResult.fail(MsgCode.FA010.get());
        }
        return ActionResult.success(MsgCode.SU010.get());
    }

    /**
     * 共享文件（创建）
     *
     * @return
     */
    @ApiOperation("分享文件/文件夹")
    @PostMapping("/{id}/Actions/Share")
    public ActionResult shareCreate(@PathVariable("id") String id, @RequestBody DocumentShareForm documentShareForm) {
        String[] shareUserId = documentShareForm.getUserId().split(",");
        boolean flag = documentService.sharecreate(id, shareUserId);
        if (flag == false) {
            return ActionResult.fail("操作失败，原文件不存在");
        }
        return ActionResult.success("操作成功");
    }

    /**
     * 共享文件（取消）
     *
     * @param id 主键值
     * @return
     */
    @ApiOperation("取消分享文件/文件夹")
    @GetMapping("/{id}/Actions/Share")
    public ActionResult shareCancel(@PathVariable("id") String id) {
        boolean flag = documentService.shareCancel(id);
        if (flag == false) {
            return ActionResult.fail("操作失败，原文件不存在");
        }
        return ActionResult.success("操作成功");
    }

    /**
     * 文件/夹移动到
     *
     * @param id   主键值
     * @param toId 将要移动到Id
     * @return
     */
    @ApiOperation("移动文件/文件夹")
    @PostMapping("/{id}/Actions/MoveTo/{toId}")
    public ActionResult moveTo(@PathVariable("id") String id, @PathVariable("toId") String toId) {
        if (id.equals(toId)) {
            return ActionResult.fail("不能移动到自己的文件夹");
        }
        boolean flag = documentService.moveTo(id, toId);
        if (flag == false) {
            return ActionResult.fail("更新失败，数据不存在");
        }
        return ActionResult.success("更新成功");
    }

    /**
     * 封装上传附件
     *
     * @param file
     * @param parentId
     * @return
     * @throws IOException
     */
    private void uploaderVO(MultipartFile file, String parentId)  {
        String fileType = UpUtil.getFileType(file);
        String name = RandomUtil.uuId();
        String fileName = file.getOriginalFilename();
        List<DocumentEntity> data = documentService.getAllList(parentId);
        String finalFileName = fileName;
        data = data.stream().filter(t -> finalFileName.equals(t.getFullName())).collect(Collectors.toList());
        if (data.size() > 0) {
            fileName = DateUtil.getNow("+8") + "-" + fileName;
        }
        //上传
        FileInfo fileInfo = fileUploadApi.uploadFile(file, fileApi.getPath(FileTypeConstant.DOCUMENT), name + "." + fileType);
        DocumentEntity entity = new DocumentEntity();
        entity.setType(1);
        entity.setFullName(file.getOriginalFilename());
        entity.setParentId(parentId);
        entity.setFileExtension(fileType);
        entity.setFilePath(fileInfo.getFilename());
        entity.setFileSize(String.valueOf(file.getSize()));
        entity.setDeleteMark(0);
        documentService.create(entity);
    }

}
