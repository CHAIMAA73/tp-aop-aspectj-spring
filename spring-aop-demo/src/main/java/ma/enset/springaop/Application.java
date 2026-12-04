package ma.enset.springaop;

import ma.enset.springaop.metier.IMetier;
import ma.enset.springaop.security.SecurityContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class Application {
    public static void main(String[] args) {
        AnnotationConfigApplicationContext context =
                new AnnotationConfigApplicationContext(AppConfig.class);
        IMetier metier = context.getBean(IMetier.class);

        SecurityContext.authenticate("admin", "1234", new String[]{"USER", "ADMIN"});
        System.out.println("Classe de l'objet injecté : " + metier.getClass().getName());

        System.out.println("\n===== Test 1 : process() =====");
        metier.process();

        System.out.println("\n===== Test 2 : compute(10, 20) =====");
        System.out.println("Résultat : " + metier.compute(10, 20));

        System.out.println("\n===== Test 3 : divide(10, 0) =====");
        try {
            metier.divide(10, 0);
        } catch (IllegalArgumentException e) {
            System.out.println("Exception récupérée dans main : " + e.getMessage());
        }

        context.close();
    }
}