//package scip;
//
//import scip.util.RedisUtil;
//import scip.util.ServletUtil;
//import scip.util.UserProvider;
//import lombok.extern.slf4j.Slf4j;
//import org.aspectj.lang.annotation.After;
//import org.aspectj.lang.annotation.Aspect;
//import org.aspectj.lang.annotation.Pointcut;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
//
//import java.util.HashSet;
//import java.util.Set;
//
///**
// * @author scip
// * @version V1.0.0
// * @copyright scip
// *
// */
//@Slf4j
//@Aspect
//@Component
//public class VisiualOpaAspect {
//
//    @Autowired
//    UserProvider userProvider;
//    @Autowired
//    private RedisUtil redisUtil;
//
//    @Pointcut("(execution(* scip.*.controller.VisualdevModelDataController.*(..))))" +
//            "|| execution(* scip.*.controller.VisualdevGenController.*(..)))")
//    public void visiualOpa() {
//
//    }
//
//    @After("visiualOpa()")
//    public void doAroundService() {
//        String method = ServletUtil.getRequest().getMethod().toLowerCase();
//        if ("put".equals(method) || "delete".equals(method) || "post".equals(method)) {
//            Set<String> allKey = new HashSet<>(16);
//            allKey.addAll(redisUtil.getAllVisiualKeys());
//            for (String key : allKey) {
//                redisUtil.remove(key);
//            }
//        }
//    }
//}
