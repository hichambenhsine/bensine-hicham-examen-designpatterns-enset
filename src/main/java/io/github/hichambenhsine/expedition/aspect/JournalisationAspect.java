package io.github.hichambenhsine.expedition.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.DeclarePrecedence;
import org.aspectj.lang.annotation.Pointcut;

@Aspect
@DeclarePrecedence("io.github.hichambenhsine.expedition.aspect.JournalisationAspect, io.github.hichambenhsine.expedition.aspect.ControleAccesAspect")
public class JournalisationAspect {

    @Pointcut("execution(* io.github.hichambenhsine.expedition.model..*(..))"
            + " || execution(* io.github.hichambenhsine.expedition.pricing..*(..))"
            + " || execution(* io.github.hichambenhsine.expedition.decorator..*(..))"
            + " || execution(* io.github.hichambenhsine.expedition.state..*(..))"
            + " || execution(* io.github.hichambenhsine.expedition.observer..*(..))")
    public void operationsMetier() {
    }

    @Pointcut("execution(* *.toString()) || execution(* *.equals(..)) || execution(* *.hashCode())")
    public void methodesTechniques() {
    }

    @Around("operationsMetier() && !methodesTechniques()")
    public Object journaliser(ProceedingJoinPoint joinPoint) throws Throwable {
        String methode = joinPoint.getSignature().toShortString();
        try {
            Object resultat = joinPoint.proceed();
            AuditLogService.enregistrer(methode, "SUCCES");
            return resultat;
        } catch (Throwable t) {
            AuditLogService.enregistrer(methode, "EXCEPTION (" + t.getClass().getSimpleName() + ": " + t.getMessage() + ")");
            throw t;
        }
    }
}
