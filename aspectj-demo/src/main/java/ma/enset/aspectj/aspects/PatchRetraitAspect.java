package ma.enset.aspectj.aspects;

import ma.enset.aspectj.entities.Compte;
import ma.enset.aspectj.metier.IMetierBanque;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;

@Aspect
public class PatchRetraitAspect {

    @Around("execution(* ma.enset.aspectj.metier.MetierBanqueImpl.retirer(..)) && args(code, montant) && target(metier)")
    public Object verifierSolde(ProceedingJoinPoint joinPoint, Long code, double montant,
                                IMetierBanque metier) throws Throwable {
        Compte compte = metier.consulter(code);
        if (compte.getSolde() < montant) {
            throw new RuntimeException("[PATCH RETRAIT] Solde insuffisant : retrait de "
                    + montant + " refusé (solde = " + compte.getSolde() + ")");
        }
        return joinPoint.proceed();
    }
}