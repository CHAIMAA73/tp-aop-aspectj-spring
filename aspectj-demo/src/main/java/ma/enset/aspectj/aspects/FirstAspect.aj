package ma.enset.aspectj.aspects;

public aspect FirstAspect {

    pointcut pc1() : execution(* ma.enset.aspectj.Application.main(..));

    before() : pc1() {
        System.out.println("--------------------------------------------");
        System.out.println("[FirstAspect .aj] Avant main : démarrage de l'application");
        System.out.println("--------------------------------------------");
    }

    after() : pc1() {
        System.out.println("--------------------------------------------");
        System.out.println("[FirstAspect .aj] Après main : fin de l'application");
        System.out.println("--------------------------------------------");
    }
}