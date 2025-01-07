package scip.listener;

import scip.config.ConfigValueUtil;
import scip.util.RedisUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class ScipListener implements ApplicationRunner {

    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private ConfigValueUtil configValueUtil;

    @Override
    public void run(ApplicationArguments args) throws Exception {
//        if ("false".equals(configValueUtil.getTestVersion())) {
//            redisUtil.removeAll();
//        }
    }
}
