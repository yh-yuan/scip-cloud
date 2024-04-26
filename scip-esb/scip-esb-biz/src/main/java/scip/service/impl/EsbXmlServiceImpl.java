package scip.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.XmlUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import scip.entity.BaseMessagebus;
import scip.entity.BaseMessagebusRouter;
import scip.mapper.BaseMessagebusMapper;
import scip.mapper.BaseMessagebusRouterMapper;
import scip.service.EsbXmlService;
import scip.util.FileDownloadUtil;
import scip.vo.FileVO;

import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * esb
 * 版本： V3.0.0
 * 版权： 上海建科(https://www.scipsoft.com)
 * 作者： scip
 * 日期： 2020-12-31
 *
 * @author ly
 */
@Slf4j
@Service
public class EsbXmlServiceImpl extends ServiceImpl<BaseMessagebusRouterMapper, BaseMessagebusRouter> implements EsbXmlService {

    /**
     * 均为绝对路径
     */
    @Value("${esb.xml_path}")
    private String esbXmlPath;

    /**
     * 均为绝对路径
     */
    @Value("${esb.source_path}")
    private String esbSourcePath;

    /**
     * 均为绝对路径
     */
    @Value("${esb.log_path}")
    private String esbLogPath;

    @Resource
    private BaseMessagebusMapper baseMessagebusMapper;

    @Resource
    private BaseMessagebusRouterMapper baseMessagebusRouterMapper;

    @Override
    public void publish(String id) {
        if (StrUtil.isEmpty(id)) {
            throw new RuntimeException("参数错误!");
        }
        QueryWrapper<BaseMessagebus> baseMessagebusQueryWrapper = new QueryWrapper();
        baseMessagebusQueryWrapper.lambda().eq(BaseMessagebus::getFId,id);
        BaseMessagebus baseMessagebus = baseMessagebusMapper.selectOne(baseMessagebusQueryWrapper);
        if (baseMessagebus == null) {
            log.info("数据不存在，请检查");
            throw new RuntimeException("数据不存在，请检查!");
        }

        QueryWrapper<BaseMessagebusRouter> query = new QueryWrapper();
        query.lambda().eq(BaseMessagebusRouter::getFBusId, id);
        List<BaseMessagebusRouter> baseMessagebusRouters = baseMessagebusRouterMapper.selectList(query);
        if (CollectionUtil.isEmpty(baseMessagebusRouters)) {
            log.info("暂无数据，不做任何操作！");
            return;
        }

        //目标文件 需要操作的文件
        String xmlPath = esbXmlPath + "/" + baseMessagebus.getFEnCode() + ".xml";
        //先删除旧文件
        FileUtil.del(xmlPath);

        //源文件模板路径
        String xmlSourcePath = esbSourcePath + "/" + "esb_source.xml";

        //复制源模板到新文件下
        FileUtil.copyFile(xmlSourcePath, xmlPath);

        //读取目标文件  准备写入
        File touch = FileUtil.touch(xmlPath);
        StringBuffer stringBuffer = new StringBuffer();

        //读取路由
        stringBuffer.append("\n");
        for (BaseMessagebusRouter baseMessagebusRouter : baseMessagebusRouters) {
            stringBuffer.append(baseMessagebusRouter.getFXml()).append("\n");
        }
        stringBuffer.append("</blueprint>");
        //写入数据 追加模式
        FileUtil.appendString(stringBuffer.toString(), touch, "UTF-8");
    }


    @Override
    public String readFile(String fileName) {
        String xmlPath = esbXmlPath + "/" + fileName + ".xml";
        boolean exist = FileUtil.exist(xmlPath);
        if (!exist) {
            throw new RuntimeException("文件不存在，请检查!");
        }
        String fileText = FileUtil.readUtf8String(xmlPath);
        return fileText;
    }

    @Override
    public void publishUpdate(FileVO fileVO) {
        //目标文件 需要操作的文件
        String xmlPath = esbXmlPath + "/" + fileVO.getFileName() + ".xml";
        //先删除旧文件
        FileUtil.del(xmlPath);

        //读取目标文件  准备写入
        File touch = FileUtil.touch(xmlPath);

        //源文件模板路径
        String xmlSourcePath = esbSourcePath + "/" + "esb_source.xml";
        String str = FileUtil.readUtf8String(xmlSourcePath);
        StringBuffer stringBuffer=new StringBuffer();
        // 源文件XML根目录
        stringBuffer.append(str);
        stringBuffer.append("\n");
        stringBuffer.append(fileVO.getText());
        stringBuffer.append("</blueprint>");
        stringBuffer.append("\n");
        //写入数据 覆盖模式
        FileUtil.writeString(stringBuffer.toString(), touch, "UTF-8");
    }

    @Override
    public void upload(MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            log.error("文件为空");
            throw new RuntimeException("文件为空");
        }

        String xmlPath = esbXmlPath + "/" + file.getOriginalFilename();
        boolean exist = FileUtil.exist(xmlPath);
        if (exist) {
            throw new RuntimeException("文件已存在，请检查!");
        }

        //目标文件 需要操作的文件
        FileUtil.writeBytes(file.getBytes(), xmlPath);
    }

    @Override
    public void download(String fileName) {
        String xmlPath = esbXmlPath + "/" + fileName + ".xml";
        boolean exist = FileUtil.exist(xmlPath);
        if (!exist) {
            throw new RuntimeException("文件不存在，请检查!");
        }
        byte[] bytes = FileUtil.readBytes(xmlPath);
        FileDownloadUtil.downloadFile(bytes, fileName+".xml", null);
    }

    @Override
    public String readLog() {
        boolean exist = FileUtil.exist(esbLogPath);
        if (!exist) {
            return null;
        }
        return FileUtil.readUtf8String(esbLogPath);
    }

    @Override
    public void downloadLog() {
        boolean exist = FileUtil.exist(esbLogPath);
        if (!exist) {
            throw new RuntimeException("文件不存在，请检查!");
        }
        byte[] bytes = FileUtil.readBytes(esbLogPath);
        FileDownloadUtil.downloadFile(bytes, "servicemix.log", null);
    }
}
