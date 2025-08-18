package literpc.proxy;

import literpc.AnnotationHandler.AnnotationMeta;
import literpc.AnnotationHandler.SpringMVCAnnotationParser;
import literpc.Registry.ServiceInstance;
import literpc.annotation.LiteRpcClient;
import literpc.controller.ServiceListController;
import literpc.utils.AnnotationUtil;
import literpc.utils.UrlBuilderUtil;
import net.sf.cglib.proxy.Callback;
import net.sf.cglib.proxy.MethodInterceptor;
import net.sf.cglib.proxy.MethodProxy;
import org.aopalliance.intercept.MethodInvocation;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.ReflectionUtils;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.client.RestTemplate;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * RPC调用处理器，负责实际的远程服务调用逻辑
 */
public class LiteRpcInvocationHandler implements InvocationHandler, MethodInterceptor {
    private final Class<?> rpcInterface;
    private final String serviceName;
    //TODO:可封装成服务列表控制器对象，对每一个serviceName进行列表控制，集成负载均衡等功能
//    private List<ServiceInstance> serviceList;
//    private final RpcPathResolverChain rpcPathResolverChain;

    private final ServiceListController serviceListController;
    private final int timeout;
    private final int retryCount;
    private final int retryInterval;
    private final RestTemplate restTemplate;


    public LiteRpcInvocationHandler(Class<?> rpcInterface, RestTemplate restTemplate
            , ServiceListController serviceListController
    ) {
        this.rpcInterface = rpcInterface;
        this.restTemplate = restTemplate;
//        this.rpcPathResolverChain = rpcPathResolverChain;
        this.serviceListController = serviceListController;
        LiteRpcClient annotation = rpcInterface.getAnnotation(LiteRpcClient.class);
        this.serviceName = AnnotationUtil.parseToName(annotation);
        //TODO serviceUrl为客户端地址请替换
//        this.serviceList = rpcPathResolverChain.resolve(annotation);
//        this.serviceUrl = annotation.url();
        this.timeout = annotation.timeout();
        this.retryCount = annotation.retryCount();
        this.retryInterval = annotation.retryInterval();
        serviceListController.addService(annotation);
    }
    @Override
    public Object intercept(Object obj, Method method, Object[] args, MethodProxy proxy) throws Throwable {
        // 如果是Object类的方法，直接调用
        if (Object.class.equals(method.getDeclaringClass())) {
            return ReflectionUtils.invokeMethod(method, obj, args);
        }
        // 获取Spring MVC注解信息
        AnnotationMeta annotationMeta = SpringMVCAnnotationParser.parseMethodAnnotations(method);

        String[] paths = annotationMeta.getPaths();
        String httpMethod = annotationMeta.getHttpMethod();

        String path = paths.length > 0 ? paths[0] : "";
        //TODO 此处处理nacos和负载均衡

        // 构建请求URL
        String url = buildUrl(path);

        // 构建请求头
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(new MediaType("application", "x-kryo"));

        // 构建请求参数
        Object requestBody = buildRequestBody(method, args);
        HttpEntity<Object> requestEntity = new HttpEntity<>(requestBody, headers);

        // 执行请求（带重试机制）
        return executeWithRetry(() -> doExecuteRequest(httpMethod, url, requestEntity, method.getReturnType(), args));
    }
    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        // 如果是Object类的方法，直接调用
        if (Object.class.equals(method.getDeclaringClass())) {
            return ReflectionUtils.invokeMethod(method, proxy, args);
        }
        // 获取Spring MVC注解信息
        AnnotationMeta annotationMeta = SpringMVCAnnotationParser.parseMethodAnnotations(method);

        String[] paths = annotationMeta.getPaths();
        String httpMethod = annotationMeta.getHttpMethod();

        String path = paths.length > 0 ? paths[0] : "";
        //TODO 此处处理nacos和负载均衡

        // 构建请求URL
        String url = buildUrl(path);

        // 构建请求头
        HttpHeaders headers = new HttpHeaders();
        switch (httpMethod) {
            case "GET":
                break;
            case "POST":
            case "PUT":
                headers.setContentType(new MediaType("application", "x-kryo"));
                break;
            default:
                throw new IllegalArgumentException("Unsupported HTTP method: " + httpMethod);
        }
//        headers.setContentType(new MediaType("application", "x-kryo"));
//        headers.setContentType(MediaType.APPLICATION_JSON);

        // 构建请求参数
        Object requestBody = buildRequestBody(method, args);
        HttpEntity<Object> requestEntity = new HttpEntity<>(requestBody, headers);

        // 执行请求（带重试机制）
        return executeWithRetry(() -> doExecuteRequest(httpMethod, url, requestEntity, method.getReturnType(), args));
    }

    private String[] getPathByAnnotation(RequestMapping requestAnnotation) {
        return !requestAnnotation.value()[0].isEmpty() ? requestAnnotation.value() : requestAnnotation.path();
    }

    private String buildUrl(String path) {
        // 路径已从Spring MVC注解提取
        if (path == null || path.isEmpty()) {
            path = "";
        }
        //TODO 负载均衡从Url切换

        // 如果指定了url，则直接使用
        // if (!serviceListController.isEmpty()) {
        ServiceInstance instance = serviceListController.getServiceLoadBalance(serviceName);
        return "http://" + instance.getIp() + ":" + instance.getPort() + (path.startsWith("/") ? path : ("/" + path));
    }

    private Object buildRequestBody(Method method, Object[] args) {
        // 简单处理：如果只有一个参数且不是基本类型，则作为请求体
        if (args != null && args.length == 1 && !method.getParameterTypes()[0].isPrimitive()) {
            return args[0];
        }

        // 多个参数则封装为Map
        if (args != null && args.length > 0) {
            Map<String, Object> paramMap = new HashMap<>();
            for (int i = 0; i < args.length; i++) {
                paramMap.put("param" + (i + 1), args[i]);
            }
            return paramMap;
        }

        return null;
    }

    private <T> T doExecuteRequest(String httpMethod, String url, HttpEntity<Object> requestEntity, Class<T> returnType, Object... uriVariables) {
        String method = httpMethod.toUpperCase();
        ResponseEntity<T> response; // 泛型改为 T，与 returnType 一致
//        if (requestEntity != null && uriVariables != null) {
//            MediaType contentType = requestEntity.getHeaders().getContentType();
//            Class<?> bodyType = uriVariables.getClass();
//
//            System.out.println("Request body type: " + bodyType);
//            System.out.println("Content-Type: " + contentType);
//
//            // 手动检查哪个转换器会被选中
//            for (HttpMessageConverter<?> converter : restTemplate.getMessageConverters()) {
//                if (converter.canWrite(bodyType, contentType)) {
//                    System.out.println("将会使用此转换器: " + converter.getClass().getSimpleName());
//                    break;
//                }
//            }
//        }

        if (uriVariables == null) {
            switch (method) {
                case "GET":
                    // 直接传入 returnType 作为 responseType，RestTemplate 会自动反序列化
                    response = restTemplate.exchange(url, HttpMethod.GET, requestEntity, returnType);
                    break;
                case "POST":
                    response = restTemplate.exchange(url, HttpMethod.POST, requestEntity, returnType);
                    break;
                case "PUT":
                    response = restTemplate.exchange(url, HttpMethod.PUT, requestEntity, returnType);
                    break;
                case "DELETE":
                    response = restTemplate.exchange(url, HttpMethod.DELETE, requestEntity, returnType);
                    break;
                default:
                    throw new IllegalArgumentException("Unsupported HTTP method: " + method);
            }
        } else {
            switch (method) {
                case "GET":
                    // 直接传入 returnType 作为 responseType，RestTemplate 会自动反序列化
                    String fullUrl = UrlBuilderUtil.buildUrlWithParams(url,requestEntity.getBody());
                    response = restTemplate.exchange(fullUrl, HttpMethod.GET, requestEntity, returnType,uriVariables);
                    break;
                case "POST":
                    response = restTemplate.exchange(url, HttpMethod.POST, requestEntity, returnType, uriVariables);
                    break;
                case "PUT":
                    response = restTemplate.exchange(url, HttpMethod.PUT, requestEntity, returnType, uriVariables);
                    break;
                case "DELETE":
                    response = restTemplate.exchange(url, HttpMethod.DELETE, requestEntity, returnType, uriVariables);
                    break;
                default:
                    throw new IllegalArgumentException("Unsupported HTTP method: " + method);
            }
        }


        if (response.getStatusCode().is2xxSuccessful()) {
            return response.getBody(); // 直接返回反序列化后的对象（类型为 T）
        } else {
            throw new RuntimeException("RPC call failed with status code: " + response.getStatusCodeValue() + ", response: " + response.getBody());
        }
    }

    private Object executeWithRetry(RpcCallable callable) throws Throwable {
        Throwable lastException = null;

        for (int i = 0; i <= retryCount; i++) {
            try {
                return callable.call();
            } catch (Exception e) {
                lastException = e;
                if (i < retryCount) {
                    TimeUnit.MILLISECONDS.sleep(retryInterval);
                }
            }
        }

        throw lastException != null ? lastException : new RuntimeException("RPC call failed after " + retryCount + " retries");
    }

    @FunctionalInterface
    private interface RpcCallable {
        Object call() throws Exception;
    }
}
