package scip.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springframework.web.multipart.MultipartFile;
import scip.entity.BaseMessagebusRouter;
import scip.vo.FileVO;
import scip.vo.HawtioRouteMessageVO;

import java.io.IOException;

/**
 * esb-impl
 * 版本： V3.0.0
 * 版权： 上海建科(https://www.scipsoft.com)
 * 作者： scip
 * 日期： 2020-12-31
 *
 * @author ly
 */
public interface EsbXmlService extends IService<BaseMessagebusRouter> {

    /**
     * 发布配置
     *
     * @param id
     */
    void publish(String id);

    /**
     * 读取某一个配置文件
     *
     * @param fileName
     * @return
     */
    String readFile(String fileName);

    /**
     * 用户指定发布 读取的配置  做全局修改后发布
     *
     * @param fileVO
     */
    void publishUpdate(FileVO fileVO);

    /**
     * 文件上传
     *
     * @param file
     */
    void upload(MultipartFile file) throws IOException;

    /**
     * 下载配置文件
     *
     * @param fileName
     * @return
     */
    void download(String fileName);

    /**
     * 读取部署日志
     *
     * @return
     */
    String readLog();

    /**
     * 下载LOG文件
     *
     * @return
     */
    void downloadLog();

    /**
     * 停止某个路由
     *
     * @param busId
     * @param routeId
     * @param status
     * @param type
     * @throws Exception
     */
    void put(String busId, String routeId, String status, String type) throws Exception;

    /**
     * 获取路由详情
     *
     * @param fBusId
     * @param routeId
     * @throws Exception
     */
    HawtioRouteMessageVO message(String fBusId, String routeId, String type) throws Exception;

    /**
     * 获取路由详情
     *
     * @param hawtioRouteMessageVO
     * @return
     * @throws Exception
     */
    IPage<HawtioRouteMessageVO> messagePage(HawtioRouteMessageVO hawtioRouteMessageVO) throws Exception;

}
