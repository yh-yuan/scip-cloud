package scip.handler;


import scip.config.SwaggerConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;
import springfox.documentation.swagger.web.SecurityConfiguration;
import springfox.documentation.swagger.web.SecurityConfigurationBuilder;
import springfox.documentation.swagger.web.UiConfiguration;
import springfox.documentation.swagger.web.UiConfigurationBuilder;

import java.util.Optional;

/**
 * 网关整合swagger
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@RestController
@RequestMapping("/swagger-resources")
public class SwaggerHandler {
    //是否开启swagger
    @Value("${swagger.enable:false}")
    private Boolean isEnable;

    @Autowired(required = false)
    private SecurityConfiguration securityConfiguration;
    @Autowired(required = false)
    private UiConfiguration uiConfiguration;
    @Autowired
    private SwaggerConfig swaggerResources;

    @GetMapping("/configuration/security")
    public Mono<ResponseEntity> securityConfiguration() {
        if (!isEnable) {
            return Mono.just((new ResponseEntity<>("当前未启用swagger", HttpStatus.OK)));
        }
        return Mono.just(new ResponseEntity<>(
                Optional.ofNullable(securityConfiguration).orElse(SecurityConfigurationBuilder.builder().build()), HttpStatus.OK));
    }

    @GetMapping("/configuration/ui")
    public Mono<ResponseEntity> uiConfiguration() {
        if (!isEnable) {
            return Mono.just((new ResponseEntity<>("当前未启用swagger", HttpStatus.OK)));
        }
        return Mono.just(new ResponseEntity<>(
                Optional.ofNullable(uiConfiguration).orElse(UiConfigurationBuilder.builder().build()), HttpStatus.OK));
    }

    @GetMapping
    public Mono<ResponseEntity> swaggerResources() {
        if (!isEnable) {
            return Mono.just((new ResponseEntity<>("当前未启用swagger", HttpStatus.OK)));
        }
        return Mono.just((new ResponseEntity<>(swaggerResources.get(), HttpStatus.OK)));
    }
}
