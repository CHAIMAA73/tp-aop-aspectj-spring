package ma.enset.springaop.aspects;

import ma.enset.springaop.annotations.SecuredByAspect;
import ma.enset.springaop.security.SecurityContext;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Aspect
@Component
@Order(1)
public class SecurityAspect {

    @Around(value = "@annotation(securedByAspect)", argNames = "joinPoint,securedByAspect")
    public Object verifierRoles(ProceedingJoinPoint joinPoint, SecuredByAspect securedByAspect) throws Throwable {
        for (String role : securedByAspect.roles()) {
            if (SecurityContext.hasRole(role)) {
                System.out.println("[@SecuredByAspect] Accès autorisé à " + joinPoint.getSignature().getName()
                        + " pour " + SecurityContext.getUsername());
                return joinPoint.proceed();
            }
        }
        throw new RuntimeException("[@SecuredByAspect] Accès refusé à " + joinPoint.getSignature().getName()
                + " pour " + SecurityContext.getUsername()
                + " : rôle requis " + Arrays.toString(securedByAspect.roles()));
    }
}