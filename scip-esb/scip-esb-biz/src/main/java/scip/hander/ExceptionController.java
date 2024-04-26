package scip.hander;

import cn.hutool.core.exceptions.ExceptionUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import scip.base.ActionResult;

/**
 * 异常捕捉
 *
 * @author ly
 */
@Slf4j
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ExceptionController {

    /**
     * 运行时异常打印
     *
     * @param ems
     * @return
     */
    @ExceptionHandler(Exception.class)
    public ActionResult baseException(Exception ems) {
        log.info("\n\t#####################  error  start ####################");
        log.error("\n\t异常信息:{}", ExceptionUtil.stacktraceToString(ems));
        log.info("\n\t#####################  error  end ####################");
        return ActionResult.fail(ems.getMessage());
    }

    /**
     * 自定义异常打印
     *
     * @param ems
     * @return
     */
    @ExceptionHandler(RuntimeException.class)
    public ActionResult baseException(RuntimeException ems) {
        log.info("\n\t#####################  error  start ####################");
        log.error("\n\t异常信息:{}", ExceptionUtil.stacktraceToString(ems));
        log.info("\n\t#####################  error  end ####################");
        return ActionResult.fail(ems.getMessage());
    }
}
