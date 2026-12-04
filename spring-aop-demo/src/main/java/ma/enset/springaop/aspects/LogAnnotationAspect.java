package ma.enset.springaop.aspects;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Order(2)
public class LogAnnotationAspect {

    @Around("@annotation(ma.enset.springaop.annotations.Log)")
    public Object log(ProceedingJoinPoint joinPoint) throws Throwable {
        System.out.println("[@Log] Début de " + joinPoint.getSignature().getName());
        long debut = System.nanoTime();
        Object resultat = joinPoint.proceed();
        long fin = System.nanoTime();
        System.out.println("[@Log] Fin de " + joinPoint.getSignature().getName()
                + " | Durée : " + (fin - debut) / 1_000_000.0 + " ms");
        return resultat;
    }
}