package literpc.kryo;

import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.HttpOutputMessage;
import org.springframework.http.MediaType;
import org.springframework.http.converter.AbstractHttpMessageConverter;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.http.converter.HttpMessageNotWritableException;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

public abstract class AbstractKryo2HttpMessageConverter extends AbstractHttpMessageConverter<Object> {
    public AbstractKryo2HttpMessageConverter(MediaType application) {
        super(application);
    }

    /**
     * Construct an {@code AbstractHttpMessageConverter} with no supported media types.
     *
     * @see #setSupportedMediaTypes
     */
    public AbstractKryo2HttpMessageConverter() {
        super(new MediaType("application", "x-kryo"));
    }

    /**
     * Indicates whether the given class is supported by this converter.
     *
     * @param clazz the class to test for support
     * @return {@code true} if supported; {@code false} otherwise
     */
    @Override
    protected boolean supports( Class<?> clazz) {
        return true;
    }

    // 反序列化：字节流 → Java对象（Kryo）
    @Override
    protected Object readInternal(Class<?> clazz, HttpInputMessage inputMessage) throws IOException, HttpMessageNotReadableException {
        Kryo kryo = KryoUtil.getInstance();
        try (Input input = new Input(inputMessage.getBody())) {
//            Thread.sleep(1000);
            return kryo.readClassAndObject(input);
        }
    }

    /**
     * Abstract template method that writes the actual body. Invoked from {@link #write}.
     *
     * @param o             the object to write to the output message
     * @param outputMessage the HTTP output message to write to
     * @throws IOException                     in case of I/O errors
     * @throws HttpMessageNotWritableException in case of conversion errors
     */
    // 序列化：Java对象 → 字节流（Kryo）
    @Override
    protected void writeInternal(Object o, HttpOutputMessage outputMessage) throws IOException, HttpMessageNotWritableException {
        Kryo kryo = KryoUtil.getInstance();
//        try (Output output = new Output(outputMessage.getBody())) {
//            kryo.writeClassAndObject(output, o);
//            output.flush();
//        }
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
             Output output = new Output(bos)) {
            kryo.writeClassAndObject(output, o);
            output.flush();
//            Thread.sleep(1000);
            outputMessage.getBody().write(bos.toByteArray());
        }
    }
}
