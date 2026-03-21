package top.sjh.week03.config;


import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;


@Component
@ConfigurationProperties(prefix = "app")//批量读取以app前缀的配置项
@Data
//Appconfig 单例模式 singleton
public class AppConfig {
    private String appName;
    private String version;
    private String description;
}
