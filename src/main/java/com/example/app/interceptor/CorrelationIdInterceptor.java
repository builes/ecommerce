package com.example.app.interceptor;

import com.example.app.util.CorrelationIdUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

@Component
public class CorrelationIdInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(CorrelationIdInterceptor.class);

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String correlationId = CorrelationIdUtil.generate();
        request.setAttribute("correlationId", correlationId);
        request.setAttribute("startTime", System.currentTimeMillis());
        return true;
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) {
        // not used
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        Object startTimeAttr = request.getAttribute("startTime");
        if (startTimeAttr != null) {
            long startTime = (long) startTimeAttr;
            long duration = System.currentTimeMillis() - startTime;

            log.info("{} {} {} {}ms {}",
                    request.getAttribute("correlationId"),
                    request.getMethod(),
                    request.getRequestURI(),
                    duration,
                    response.getStatus()
            );
        }

        CorrelationIdUtil.remove();
    }
}
