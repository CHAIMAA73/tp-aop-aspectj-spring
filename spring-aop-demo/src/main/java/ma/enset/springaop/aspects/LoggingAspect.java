package ma.enset.springaop.aspects;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Aspect
@Component
public class LoggingAspect {

    @Pointcut("execution(* ma.enset.springaop.metier.MetierImpl.*(..))")
    public void metierMethods() {
    }

    @Before("metierMethods()")
    public void avant(JoinPoint joinPoint) {
        System.out.println("[Spring AOP - BEFORE] Avant " + joinPoint.getSignature().getName()
                + " | Arguments : " + Arrays.toString(joinPoint.getArgs()));
    }

    @Around("metierMethods()")
    public Object duree(ProceedingJoinPoint joinPoint) throws Throwable {
        long debut = System.nanoTime();
        try {
            return joinPoint.proceed();
        } finally {
            long fin = System.nanoTime();
            System.out.println("[Spring AOP - AROUND] Durée de " + joinPoint.getSignature().getName()
                    + " : " + (fin - debut) / 1_000_000.0 + " ms");
        }
    }

    @AfterReturning(pointcut = "metierMethods()", returning = "resultat")
    public void apresRetour(JoinPoint joinPoint, Object resultat) {
        System.out.println("[Spring AOP - AFTER RETURNING] " + joinPoint.getSignature().getName()
                + " a retourné : " + resultat);
    }

    @AfterThrowing(pointcut = "metierMethods()", throwing = "exception")
    public void apresException(JoinPoint joinPoint, Throwable exception) {
        System.out.println("[Spring AOP - AFTER THROWING] " + joinPoint.getSignature().getName()
                + " a levé : " + exception.getMessage());
    }

    @After("metierMethods()")
    public void apres(JoinPoint joinPoint) {
        System.out.println("[Spring AOP - AFTER] Après " + joinPoint.getSignature().getName());
    }
}