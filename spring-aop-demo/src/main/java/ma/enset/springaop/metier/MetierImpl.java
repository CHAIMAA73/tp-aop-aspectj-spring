package ma.enset.springaop.metier;

import ma.enset.springaop.annotations.Log;
import ma.enset.springaop.annotations.SecuredByAspect;
import org.springframework.stereotype.Component;

@Component
public class MetierImpl implements IMetier {

    @Override
    @Log
    @SecuredByAspect(roles = {"USER", "ADMIN"})
    public void process() {
        System.out.println("Exécution de process() : traitement métier...");
    }

    @Override
    @Log
    @SecuredByAspect(roles = {"ADMIN"})
    public double compute(double a, double b) {
        System.out.println("Exécution de compute(" + a + ", " + b + ")");
        return a + b;
    }

    @Override
    public double divide(double a, double b) {
        System.out.println("Exécution de divide(" + a + ", " + b + ")");
        if (b == 0) {
            throw new IllegalArgumentException("Division par zéro interdite");
        }
        return a / b;
    }
}