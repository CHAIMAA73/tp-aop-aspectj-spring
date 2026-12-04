package ma.enset.aspectj;

import ma.enset.aspectj.entities.Compte;
import ma.enset.aspectj.metier.IMetierBanque;
import ma.enset.aspectj.metier.MetierBanqueImpl;

import java.util.Scanner;

public class Application {
    public static void main(String[] args) {
        new Application().start();
    }

    public void start() {
        System.out.println("===== APPLICATION BANCAIRE =====");
        Scanner scanner = new Scanner(System.in);
        IMetierBanque metier = new MetierBanqueImpl();

        System.out.print("Code du compte : ");
        Long code = Long.parseLong(scanner.nextLine().trim());
        System.out.print("Solde initial : ");
        double solde = Double.parseDouble(scanner.nextLine().trim());
        metier.addCompte(new Compte(code, solde));
        System.out.println("Compte créé : " + metier.consulter(code));

        boolean continuer = true;
        while (continuer) {
            System.out.print("\nV : Verser | R : Retirer | C : Consulter | Q : Quitter -> ");
            String choix = scanner.nextLine().trim().toUpperCase();
            try {
                switch (choix) {
                    case "V" -> {
                        System.out.print("Montant à verser : ");
                        double montant = Double.parseDouble(scanner.nextLine().trim());
                        metier.verser(code, montant);
                    }
                    case "R" -> {
                        System.out.print("Montant à retirer : ");
                        double montant = Double.parseDouble(scanner.nextLine().trim());
                        metier.retirer(code, montant);
                    }
                    case "C" -> {
                    }
                    case "Q" -> continuer = false;
                    default -> System.out.println("Choix invalide !");
                }
                if (continuer) {
                    System.out.println("État du compte : " + metier.consulter(code));
                }
            } catch (Exception e) {
                System.out.println("Erreur : " + e.getMessage());
            }
        }
        System.out.println("Fin de l'application.");
    }
}