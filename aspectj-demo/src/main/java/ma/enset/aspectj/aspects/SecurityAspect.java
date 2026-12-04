package ma.enset.aspectj.aspects;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;

import java.util.Scanner;

@Aspect
public class SecurityAspect {

    @Around("execution(* ma.enset.aspectj.Application.main(..))")
    public Object authentification(ProceedingJoinPoint joinPoint) throws Throwable {
        Scanner scanner = new Scanner(System.in);
        System.out.println("===== AUTHENTIFICATION =====");
        System.out.print("Username : ");
        String username = scanner.nextLine().trim();
        System.out.print("Password : ");
        String password = scanner.nextLine().trim();

        if (username.equals("admin") && password.equals("1234")) {
            System.out.println("[SECURITE] Accès autorisé");
            return joinPoint.proceed();
        } else {
            System.out.println("[SECURITE] Accès refusé : identifiants incorrects");
            return null;
        }
    }
}