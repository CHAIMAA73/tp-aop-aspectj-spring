package ma.enset.aspectj.metier;

import ma.enset.aspectj.entities.Compte;

public interface IMetierBanque {
    void addCompte(Compte compte);
    void verser(Long code, double montant);
    void retirer(Long code, double montant);
    Compte consulter(Long code);
}