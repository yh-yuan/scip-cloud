package scip.controller;


import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import scip.base.ActionResult;
import scip.service.EsbXmlService;
import scip.vo.FileVO;

import javax.annotation.Resource;
import java.io.IOException;

/**
 * exb-xml文件操作
 * 版本： V3.0.0
 * 版权： 上海建科(https://www.scipsoft.com)
 * 作者： scip
 * 日期： 2020-12-31
 * <p>
 * esb-xml读写操作
 *
 * @author ly
 */
@RestController
@Api(value = "esb-xml", tags = "esb-xml")
@RequestMapping("/api/esb")
public class EsbXmlController {

    @Resource
    private EsbXmlService esbXmlService;

    /**
     * 发布XML配置  针对某一文件用户自己定义的配置  后端会全部重写 新建文件
     *
     * @param id
     * @return
     */
    @ApiOperation("发布配置")
    @GetMapping("/publish/{id}")
    public ActionResult publish(@PathVariable String id) {
        esbXmlService.publish(id);
        return ActionResult.success(id);
    }

    /**
     * 用户指定读取某一个文件
     *
     * @param fileName
     * @return
     */
    @ApiOperation("读取文件")
    @GetMapping("/readFile/{fileName}")
    public ActionResult readFile(@PathVariable String fileName) {
        String fileText = esbXmlService.readFile(fileName);
        return ActionResult.success(fileText);
    }

    /**
     * 用户指定发布 读取已存在配置  做全局修改后发布
     *
     * @param fileVO
     * @return
     */
    @ApiOperation("用户指定发布 上传的配置")
    @PostMapping("/publish/update")
    @ResponseBody
    public ActionResult publishUpdate(@RequestBody FileVO fileVO) {
        esbXmlService.publishUpdate(fileVO);
        return ActionResult.success(fileVO.getFileName());
    }

    /**
     * 用户上传文件 上传至ESB部署目录
     *
     * @param file
     * @return
     * @throws IOException
     */
    @PostMapping("/uploadExcel")
    public ActionResult upload(@RequestParam("file") MultipartFile file) throws IOException {
        esbXmlService.upload(file);
        return ActionResult.success();
    }

    /**
     * 下载文件 不带扩展名 下载ESB部署目录文件
     *
     * @param fileName
     * @return
     */
    @ApiOperation("下载文件")
    @GetMapping("download/{fileName}")
    public void download(@PathVariable String fileName) {
        esbXmlService.download(fileName);
    }

    /**
     * 读取部署日志
     *
     * @return
     */
    @ApiOperation("读取部署日志")
    @GetMapping("/readLog")
    public ActionResult readLog() {
        String fileText = esbXmlService.readLog();
        return ActionResult.success(fileText);
    }

    @ApiOperation("下载LOG文件")
    @GetMapping("downloadLog")
    public void downloadLog() {
        esbXmlService.downloadLog();
    }

}
