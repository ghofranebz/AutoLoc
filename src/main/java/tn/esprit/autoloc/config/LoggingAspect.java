package tn.esprit.autoloc.config;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * Spring AOP - TP 01 : journalisation de la couche service.
 * Aspect = cette classe ; Pointcut = les méthodes de service.impl ; Advice = @Before / @After ;
 * Join Point = l'exécution d'une méthode de service.
 */
@Aspect
@Component
public class LoggingAspect {

    private static final Logger log = LoggerFactory.getLogger(LoggingAspect.class);

    /** Pointcut : toute méthode des classes du package service.impl. */
    @Pointcut("execution(* tn.esprit.autoloc.service.impl.*.*(..))")
    public void coucheService() {
        // méthode vide : elle ne sert qu'à porter l'expression du pointcut
    }

    /** Advice @Before : nom de la méthode + valeurs des paramètres, AVANT l'exécution. */
    @Before("coucheService()")
    public void avant(JoinPoint joinPoint) {
        if (log.isInfoEnabled()) {   // Arrays.toString n'est calculé que si le log INFO est actif
            log.info("[AOP] -> {}.{} avec {}",
                    joinPoint.getSignature().getDeclaringType().getSimpleName(),
                    joinPoint.getSignature().getName(),
                    Arrays.toString(joinPoint.getArgs()));
        }
    }

    /** Advice @After : s'exécute APRÈS la méthode, dans tous les cas (comme un finally). */
    @After("coucheService()")
    public void apres(JoinPoint joinPoint) {
        log.info("[AOP] <- {}.{} terminée",
                joinPoint.getSignature().getDeclaringType().getSimpleName(),
                joinPoint.getSignature().getName());
    }
}