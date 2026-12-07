package tn.esprit.autoloc.config;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Spring AOP - TP 02 : mesure du temps d'exécution des méthodes de service (advice @Around).
 * Signale les méthodes qui dépassent 1000 ms.
 */
@Aspect
@Component
public class PerformanceAspect {

    private static final Logger log = LoggerFactory.getLogger(PerformanceAspect.class);
    private static final long SEUIL_MS = 1000;

    @Around("execution(* tn.esprit.autoloc.service.impl.*.*(..))")
    public Object mesurer(ProceedingJoinPoint joinPoint) throws Throwable {
        long debut = System.currentTimeMillis();
        try {
            return joinPoint.proceed();   // exécute la vraie méthode et renvoie SON résultat
        } finally {
            long duree = System.currentTimeMillis() - debut;
            String methode = joinPoint.getSignature().getDeclaringType().getSimpleName()
                    + "." + joinPoint.getSignature().getName();
            if (duree > SEUIL_MS) {
                log.warn("[AOP][LENT] {} a pris {} ms (seuil {} ms)", methode, duree, SEUIL_MS);
            } else {
                log.info("[AOP] {} exécutée en {} ms", methode, duree);
            }
        }
    }
}