package manager.config;

import jakarta.servlet.http.HttpServletRequest;
import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Configuration
public class FeignClientConfig {

    @Bean
    public RequestInterceptor requestInterceptor() {
        return requestTemplate -> {
            ServletRequestAttributes attributes =
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes == null) {
                return;
            }

            HttpServletRequest request = attributes.getRequest();
            String correlationId = request.getHeader(CorrelationIdFilter.CORRELATION_ID_HEADER);
            String authorization = request.getHeader("Authorization");

            if (correlationId != null) {
                requestTemplate.header(CorrelationIdFilter.CORRELATION_ID_HEADER, correlationId);
            }
            if (authorization != null) {
                requestTemplate.header("Authorization", authorization);
            }
        };
    }
}
