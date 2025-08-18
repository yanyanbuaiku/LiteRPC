package literpc.proxy;

import literpc.annotation.LiteRpcClient;
import literpc.controller.ServiceListController;
import literpc.pathResolver.RpcPathResolverChain;
import net.sf.cglib.proxy.Enhancer;
import org.springframework.beans.factory.FactoryBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.Assert;
import org.springframework.web.client.RestTemplate;

import java.lang.reflect.Proxy;
import java.util.concurrent.BlockingDeque;
import java.util.concurrent.LinkedBlockingDeque;

/**
 * 用于创建LiteRPC客户端代理对象的FactoryBean
 */
public class LiteRpcClientFactoryBean<T> implements FactoryBean<T>, InitializingBean {
    private final Class<T> rpcInterface;
    private LiteRpcInvocationHandler invocationHandler;
    //所有@LiteRpcClient的引用列表
//    public static BlockingDeque<LiteRpcClient> allRpcInterface = new LinkedBlockingDeque<>();

    @Autowired
    private RestTemplate restTemplate;
    @Autowired
    private RpcPathResolverChain rpcPathResolverChain;
    @Autowired
    ServiceListController serviceListController;

    public LiteRpcClientFactoryBean(Class<T> rpcInterface) {
        this.rpcInterface = rpcInterface;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        Assert.notNull(rpcInterface, "RPC interface must not be null");
        Assert.isTrue(rpcInterface.isInterface(), "The target type must be an interface");
        LiteRpcClient annotation = rpcInterface.getAnnotation(LiteRpcClient.class);
        Assert.notNull(annotation, "The interface must be annotated with @LiteRpcClient");
        //加入其中
//        allRpcInterface.add(annotation);
        // 创建调用处理器
        this.invocationHandler = new LiteRpcInvocationHandler(
                rpcInterface,
                restTemplate,
                serviceListController
        );
    }

    @Override
    @SuppressWarnings("unchecked")
    public T getObject() throws Exception {
        //TODO 改造cglib代理

        // 使用CGLIB动态代理
        Enhancer enhancer = new Enhancer();
        // 设置父类为接口类型（CGLIB通过创建接口的子类来实现代理）
        enhancer.setSuperclass(rpcInterface);
        // 设置回调方法
        enhancer.setCallback(invocationHandler);
        // 创建代理对象
        return (T) enhancer.create();
//        return (T) Proxy.newProxyInstance(
//                rpcInterface.getClassLoader(),
//                new Class<?>[]{rpcInterface},//类的接口
//                invocationHandler//实现了InvocationHandler 的处理器
//        );
    }

    @Override
    public Class<?> getObjectType() {
        return rpcInterface;
    }

    @Override
    public boolean isSingleton() {
        return true;
    }
}
