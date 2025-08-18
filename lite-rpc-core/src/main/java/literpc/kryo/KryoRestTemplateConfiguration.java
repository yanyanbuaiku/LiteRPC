package literpc.kryo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.annotation.PostConstruct;
import java.util.List;

@Configuration
@ConditionalOnBean(RestTemplate.class)
public class KryoRestTemplateConfiguration implements WebMvcConfigurer {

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

    /**
     * 注册@RequestBody的内容转换器
     *
     * @param converters initially an empty list of converters
     */
    @Override
    public void configureMessageConverters(List<HttpMessageConverter<?>> converters) {
        System.out.println("添加Kryo的 @RequestBody 注解处理器");
        converters.add(new KryoHttpMessageConverter());
    }
}
