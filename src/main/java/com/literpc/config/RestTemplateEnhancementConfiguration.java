package com.literpc.config;

import com.literpc.kryo.KryoHttpMessageConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

import javax.annotation.PostConstruct;

@Configuration
@ConditionalOnBean(RestTemplate.class)
public class RestTemplateEnhancementConfiguration {

    @Autowired
    private RestTemplate restTemplate;

    @PostConstruct
    public RestTemplate enhanceRestTemplate() {
        // 检查是否已经存在KryoHttpMessageConverter
        boolean hasKryoConverter = restTemplate.getMessageConverters().stream()
                .anyMatch(converter -> converter instanceof KryoHttpMessageConverter);

        // 如果不存在Kryo转换器，则添加它
        if (!hasKryoConverter) {
            System.out.println("扩展 RestTemplate 的 Kryo 消息转换器");
            restTemplate.getMessageConverters().add(new KryoHttpMessageConverter());
        }
        return restTemplate;
    }
}
