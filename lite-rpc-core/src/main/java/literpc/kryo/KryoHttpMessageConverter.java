package literpc.kryo;

import literpc.kryo.AbstractJackson2HttpMessageConverter;
import org.springframework.http.MediaType;

public class KryoHttpMessageConverter extends AbstractJackson2HttpMessageConverter {
    // 构造函数：指定支持的 Content-Type（如 application/x-kryo）
    public KryoHttpMessageConverter() {
        super(new MediaType("application", "x-kryo"));
    }
}
