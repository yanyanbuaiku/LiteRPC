package com.literpc.AnnotationHandler;

/**
 * liteRPC的注解元数据
 */
public class AnnotationMeta {
    String[] paths;
    String httpMethod;

    public String getHttpMethod() {
        return httpMethod;
    }

    public String[] getPaths() {
        return paths;
    }

    AnnotationMeta(String[] paths, String httpMethod) {
        this.paths = paths;
        this.httpMethod = httpMethod;
    }
}
