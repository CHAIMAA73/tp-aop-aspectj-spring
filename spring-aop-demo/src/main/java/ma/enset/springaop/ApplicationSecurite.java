package ma.enset.springaop;

import ma.enset.springaop.metier.IMetier;
import ma.enset.springaop.security.SecurityContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class ApplicationSecurite {
    public static void main(String[] args) {
        AnnotationConfigApplicationContext context =
                new AnnotationConfigApplicationContext(AppConfig.class);
        IMetier metier = context.getBean(IMetier.class);

        System.out.println("===== Cas 1 : utilisateur avec le rôle USER =====");
        SecurityContext.authenticate("user1", "1234", new String[]{"USER"});
        executer(metier);

        System.out.println("\n===== Cas 2 : administrateur avec les rôles USER et ADMIN =====");
        SecurityContext.authenticate("admin", "1234", new String[]{"USER", "ADMIN"});
        executer(metier);

        context.close();
    }

    private static void executer(IMetier metier) {
        try {
            metier.process();
        } catch (RuntimeException e) {
            System.out.println(e.getMessage());
        }
        try {
            System.out.println("Résultat compute : " + metier.compute(5, 7));
        } catch (RuntimeException e) {
            System.out.println(e.getMessage());
        }
    }
}