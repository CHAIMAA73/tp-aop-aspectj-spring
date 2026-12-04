package ma.enset.aspectj.aspects;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;

import java.util.Arrays;

@Aspect
public class LoggingAspect {

    @Pointcut("execution(* ma.enset.aspectj.metier.MetierBanqueImpl.*(..))")
    public void metierMethods() {
    }

    @Before("metierMethods()")
    public void avant(JoinPoint joinPoint) {
        System.out.println("[LOG - BEFORE] Avant " + joinPoint.getSignature().getName()
                + " | Arguments : " + Arrays.toString(joinPoint.getArgs()));
    }

    @After("metierMethods()")
    public void apres(JoinPoint joinPoint) {
        System.out.println("[LOG - AFTER] Après " + joinPoint.getSignature().getName());
    }

    @Around("metierMethods()")
    public Object duree(ProceedingJoinPoint joinPoint) throws Throwable {
        long debut = System.nanoTime();
        Object resultat = joinPoint.proceed();
        long fin = System.nanoTime();
        System.out.println("[LOG - AROUND] Durée de " + joinPoint.getSignature().getName()
                + " : " + (fin - debut) / 1_000_000.0 + " ms");
        return resultat;
    }
}