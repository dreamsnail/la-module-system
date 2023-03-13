package com.kylin.system.common.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpServletResponseWrapper;
import java.io.CharArrayWriter;
import java.io.PrintWriter;

/**
 * @author wuhao
 * @version 1.0 - 2022/6/28
 */
public class AccessLogInterceptor implements HandlerInterceptor {
    private static Logger logger = LoggerFactory.getLogger(AccessLogInterceptor.class);


    private String apiUrl = "";
    private long beginTime = System.currentTimeMillis();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {

        apiUrl = request.getRequestURI();
        String body = "";
        logger.debug("Access Auth Interceptor - 进入拦截器");
//        if (request instanceof HttpServletRequestWrapper) {
//            HttpServletRequestWrapper requestWrapper = (HttpServletRequestWrapper) request;
////            body = requestWrapper..getStringBody();
//        }
//        if (handler instanceof HandlerMethod) {
//            HandlerMethod handlerMethod = (HandlerMethod) handler;
//            Method method = handlerMethod.getMethod();
//            Class[] paramTypes = method.getParameterTypes();
//            String paramTypesString = Arrays.stream(paramTypes).map(p -> p.getName()).collect(joining(","));
//
//            Parameter[] methodParameters = method.getParameters();
////            if (methodParameters.length == 0) {
////                return false;
////            }
//            Parameter methodParameter = methodParameters[0];
//            String parameterName = methodParameter.getName();
//            String parameterClass = methodParameter.getType().getCanonicalName();
//            String parameterVelue = request.getParameter(parameterName);
//            if (Strings.isNullOrEmpty(parameterVelue)) {
//                parameterVelue = body;
//            }
//            logger.info("请求方法:{},请求参数类型:{},请求值:{}", method.getName(), parameterClass, parameterVelue);
//        }
        return true;
    }

    /**
     * This implementation is empty.
     */
    @Override
    public void postHandle(
            HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView)
            throws Exception {

//        System.out.println("afterCompletion: ------>" + this.apiUrl + (System.currentTimeMillis() - beginTime));

//可以获取response中数据的response包装器
//        ResponseWapper wapper=new ResponseWapper((HttpServletResponse)response);
//        System.out.println(new String(wapper.getResponseData()));
    }

    /**
     * This implementation is empty.
     */
    @Override
    public void afterCompletion(
            HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex)
            throws Exception {
//        System.out.println("afterCompletion: ------>" + this.apiUrl + (System.currentTimeMillis() - beginTime));
//        System.out.println();

//可以获取response中数据的response包装器
        ResponseWapper wapper=new ResponseWapper((HttpServletResponse)response);
        System.out.println(new String(wapper.getResponseData()));
        System.out.println(response.getBufferSize());
//        if (handler instanceof HandlerMethod) {
//            Object ben = ((HandlerMethod) handler).getBean();
//            System.out.println(JSON.toJSON(ben));
//        }

        // 使用我们自定义的响应包装器来包装原始的ServletResponse
//        ResponseWrapper wrapper = new ResponseWrapper(response);
//        System.out.println(wrapper.getResult());

//        final String string = response.getWriter().toString();
//        System.out.println(string);

//        HttpServletResponseWrapper wrapper = new HttpServletResponseWrapper(response);



//        System.out.println("ssss===>"+wrapper.getWriter().toString());





    }




    public class ResponseWrapper extends HttpServletResponseWrapper {
        private PrintWriter cachedWriter;
        private CharArrayWriter bufferedWriter;

        public ResponseWrapper(HttpServletResponse response) {
            super(response);
            // 这个是我们保存返回结果的地方
            bufferedWriter = new CharArrayWriter();
            // 这个是包装PrintWriter的，让所有结果通过这个PrintWriter写入到bufferedWriter中
            cachedWriter = new PrintWriter(bufferedWriter);
        }

        @Override
        public PrintWriter getWriter() {
            return cachedWriter;
        }

        /**
         * 获取原始的HTML页面内容。
         * @return
         */
        public String getResult() {
            return bufferedWriter.toString();
        }
    }

}
