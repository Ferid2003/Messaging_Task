package farid.aghazada.service2.Component;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class TransactionLoggerFilter implements Filter {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    static final String TRACE_ID_HEADER = "X-Trace-Id";
    static final String MDC_KEY = "traceId";

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) {
        HttpServletRequest  httpRequest  = (HttpServletRequest)  req;
        HttpServletResponse httpResponse = (HttpServletResponse) res;

        String incomingTraceId = httpRequest.getHeader(TRACE_ID_HEADER);
        String traceId = (incomingTraceId != null && !incomingTraceId.isBlank())
                ? incomingTraceId
                : "NO-TRACE";
        MDC.put(MDC_KEY, traceId);

        logger.info("[TRANSACTION] Request: {} {}", httpRequest.getMethod(), httpRequest.getRequestURI());

        try {
            chain.doFilter(req, res);
            logger.info("[TRANSACTION] Response: {}", httpResponse.getStatus());
        } catch (Exception e) {
            logger.error("[TRANSACTION] Response: ERROR - {}", e.getMessage());
            throw new RuntimeException(e);
        } finally {
            MDC.remove(MDC_KEY);
        }
    }
}
