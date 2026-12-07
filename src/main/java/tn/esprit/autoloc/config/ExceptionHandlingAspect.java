package tn.esprit.autoloc.config;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Spring AOP - TP 03 : journalisation centralisée des exceptions levées par la couche service
 * (advice @AfterThrowing). La réponse HTTP reste produite par GlobalExceptionHandler.
 */
@Aspect
@Component
public class ExceptionHandlingAspect {

    private static final Logger log = LoggerFactory.getLogger(ExceptionHandlingAspect.class);

    @AfterThrowing(pointcut = "execution(* tn.esprit.autoloc.service.impl.*.*(..))", throwing = "exception")
    public void journaliserException(JoinPoint joinPoint, Exception exception) {
        log.error("[AOP][ERREUR] {}.{} a levé {} : {}",
                joinPoint.getSignature().getDeclaringType().getSimpleName(),
                joinPoint.getSignature().getName(),
                exception.getClass().getSimpleName(),
                exception.getMessage());
    }
}