package farid.aghazada.service2.Aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LoggingAspect {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Around("execution(* farid.aghazada.service2.Controller.*.*(..))")
    public Object logRestCall(ProceedingJoinPoint joinPoint) throws Throwable {
        return logCall("REST", joinPoint);
    }

    @Around("execution(* farid.aghazada.service2.Service.*.*(..))")
    public Object logServiceCall(ProceedingJoinPoint joinPoint) throws Throwable {
        return logCall("SERVICE", joinPoint);
    }

    private Object logCall(String layer, ProceedingJoinPoint joinPoint) throws Throwable {
        String method = joinPoint.getSignature().toShortString();

        logger.info("[{}] -> {}", layer, method);

        try {
            Object result = joinPoint.proceed();
            logger.info("[{}] <- {}", layer, method);
            return result;
        } catch (Exception e) {
            logger.error("[{}] <- {} threw: {}", layer, method, e.getMessage());
            throw e;
        }
    }
}
