# Activité Pratique N°5 – Programmation Orientée Aspect (AspectJ et Spring AOP)

**Réalisé par :** Chaimaa Zandar – GLSID3, ENSET Mohammedia
**Encadrant :** Pr. Mohamed YOUSSFI

---

## 1. Objectif

Mettre en œuvre la **programmation orientée aspect (AOP)** en Java avec deux approches :
- **AspectJ** : tissage des aspects **à la compilation** grâce au compilateur `ajc` ;
- **Spring AOP** : tissage des aspects **à l'exécution** grâce aux proxies créés par Spring.

Les aspects réalisés traitent des **préoccupations transversales** : journalisation, mesure du temps d'exécution, sécurité (authentification et rôles) et correction d'un comportement métier, sans modifier le code métier.

## 2. Notions de base de l'AOP

| Notion | Définition |
|---|---|
| **Aspect** | Module qui regroupe une préoccupation transversale (log, sécurité…) |
| **Join point** | Point d'exécution du programme où un aspect peut intervenir (exécution d'une méthode) |
| **Pointcut** | Expression qui sélectionne un ensemble de join points, par exemple `execution(* ma.enset..*(..))` |
| **Advice** | Code exécuté sur les join points sélectionnés |
| **Weaving (tissage)** | Opération qui intègre les aspects dans le code de l'application |

**Types d'advices :**
| Advice | Moment d'exécution |
|---|---|
| `@Before` | Avant la méthode |
| `@After` | Après la méthode, dans tous les cas |
| `@AfterReturning` | Après la méthode, si elle se termine normalement (accès au résultat) |
| `@AfterThrowing` | Après la méthode, si elle lève une exception |
| `@Around` | Autour de la méthode : peut agir avant et après, et décider de l'exécuter ou non avec `proceed()` |

## 3. Structure du projet

Le projet est un projet **Maven multi-modules** :

```
tp-aop-aspectj-spring
├── pom.xml                                  (projet parent)
├── captures
├── aspectj-demo                             (Partie 1 : AspectJ)
│   ├── pom.xml
│   └── src/main/java/ma/enset/aspectj
│       ├── Application.java
│       ├── entities
│       │   └── Compte.java
│       ├── metier
│       │   ├── IMetierBanque.java
│       │   └── MetierBanqueImpl.java
│       └── aspects
│           ├── FirstAspect.aj
│           ├── LoggingAspect.java
│           ├── SecurityAspect.java
│           └── PatchRetraitAspect.java
└── spring-aop-demo                          (Partie 2 : Spring AOP)
    ├── pom.xml
    └── src/main/java/ma/enset/springaop
        ├── AppConfig.java
        ├── Application.java
        ├── ApplicationSecurite.java
        ├── metier
        │   ├── IMetier.java
        │   └── MetierImpl.java
        ├── annotations
        │   ├── Log.java
        │   └── SecuredByAspect.java
        ├── security
        │   └── SecurityContext.java
        └── aspects
            ├── LoggingAspect.java
            ├── LogAnnotationAspect.java
            └── SecurityAspect.java
```

---

## 4. Partie 1 : AspectJ

### 4.1 Configuration
Le module `aspectj-demo` est compilé par le compilateur AspectJ (`ajc`) grâce au plugin `aspectj-maven-plugin`. La compilation Java classique est désactivée pour que **toutes** les classes soient compilées et tissées par `ajc`.

```xml
<plugin>
    <groupId>dev.aspectj</groupId>
    <artifactId>aspectj-maven-plugin</artifactId>
    <version>1.14.1</version>
    <configuration>
        <complianceLevel>17</complianceLevel>
        <showWeaveInfo>true</showWeaveInfo>
        <forceAjcCompile>true</forceAjcCompile>
    </configuration>
    <executions>
        <execution>
            <goals><goal>compile</goal></goals>
        </execution>
    </executions>
</plugin>
```

Exécution : `mvn clean compile` (tissage), puis lancement de `ma.enset.aspectj.Application` avec `aspectjrt` dans le classpath.

### 4.2 Application métier (sans aspects)
Une application bancaire simple permet de créer un compte, puis de verser, retirer et consulter :
- `Compte` : code et solde ;
- `IMetierBanque` / `MetierBanqueImpl` : `addCompte`, `verser`, `retirer`, `consulter` ;
- `Application` : menu en console.

Le code métier ne contient **aucun** traitement de journalisation ni de sécurité, et `retirer()` ne vérifie pas le solde.

![Application sans aspects](captures/aspectj-sans-aspect.png)

*Figure 1 : Application bancaire exécutée sans aspects*

### 4.3 Premier aspect en syntaxe native AspectJ (`.aj`)
```java
public aspect FirstAspect {
    pointcut pc1() : execution(* ma.enset.aspectj.Application.main(..));

    before() : pc1() {
        System.out.println("[FirstAspect .aj] Avant main : démarrage de l'application");
    }

    after() : pc1() {
        System.out.println("[FirstAspect .aj] Après main : fin de l'application");
    }
}
```
L'aspect s'exécute avant et après la méthode `main` sans que la classe `Application` soit modifiée.

![Premier aspect](captures/aspectj-first-aspect.png)

*Figure 2 : Exécution du premier aspect en syntaxe .aj*

### 4.4 Aspect de journalisation avec annotations
```java
@Aspect
public class LoggingAspect {
    @Pointcut("execution(* ma.enset.aspectj.metier.MetierBanqueImpl.*(..))")
    public void metierMethods() {}

    @Before("metierMethods()")
    public void avant(JoinPoint joinPoint) { ... }

    @Around("metierMethods()")
    public Object duree(ProceedingJoinPoint joinPoint) throws Throwable {
        long debut = System.nanoTime();
        Object resultat = joinPoint.proceed();
        long fin = System.nanoTime();
        ...
        return resultat;
    }

    @After("metierMethods()")
    public void apres(JoinPoint joinPoint) { ... }
}
```
Chaque méthode métier est journalisée avant et après son exécution, avec ses arguments et sa durée.

**Remarque :** dans un même aspect AspectJ, l'ordre de déclaration des advices détermine leur priorité. Déclarer `@After` avant `@Around` provoque l'erreur *circular advice precedence* ; il faut donc placer `@After` en dernier.

![Journalisation AspectJ](captures/aspectj-logging.png)

*Figure 3 : Journalisation des méthodes métier avec LoggingAspect*

### 4.5 Aspect de sécurité et correctif du retrait
**`SecurityAspect`** entoure `main` avec `@Around` : l'application ne démarre que si les identifiants sont corrects.
```java
@Around("execution(* ma.enset.aspectj.Application.main(..))")
public Object authentification(ProceedingJoinPoint joinPoint) throws Throwable {
    // lecture du username et du password
    if (username.equals("admin") && password.equals("1234")) {
        return joinPoint.proceed();
    }
    System.out.println("[SECURITE] Accès refusé : identifiants incorrects");
    return null;
}
```

**`PatchRetraitAspect`** corrige le comportement de `retirer()` sans modifier `MetierBanqueImpl` : le retrait est refusé si le solde est insuffisant.
```java
@Around("execution(* ma.enset.aspectj.metier.MetierBanqueImpl.retirer(..)) && args(code, montant) && target(metier)")
public Object verifierSolde(ProceedingJoinPoint joinPoint, Long code, double montant,
                            IMetierBanque metier) throws Throwable {
    Compte compte = metier.consulter(code);
    if (compte.getSolde() < montant) {
        throw new RuntimeException("[PATCH RETRAIT] Solde insuffisant ...");
    }
    return joinPoint.proceed();
}
```

![Sécurité et retrait](captures/aspectj-securite-retrait.png)

*Figure 4 : Accès refusé avec un mauvais mot de passe, puis retrait de 10000 refusé (solde de 5000)*

---

## 5. Partie 2 : Spring AOP

### 5.1 Configuration
Le module `spring-aop-demo` utilise `spring-context` et `aspectjweaver`. Spring AOP utilise la syntaxe d'annotations d'AspectJ, mais le tissage se fait à l'exécution, à l'aide de **proxies**.

```java
@Configuration
@ComponentScan("ma.enset.springaop")
@EnableAspectJAutoProxy
public class AppConfig {
}
```
- `@ComponentScan` détecte les beans (`MetierImpl`) et les aspects (`@Aspect @Component`) ;
- `@EnableAspectJAutoProxy` active la création automatique des proxies.

L'objet récupéré avec `context.getBean(IMetier.class)` n'est donc pas directement `MetierImpl`, mais un **proxy** (`jdk.proxy...$Proxy`) qui applique les aspects avant de déléguer à `MetierImpl`.

### 5.2 Les 5 types d'advices
Le métier `IMetier` / `MetierImpl` propose `process()`, `compute(a, b)` et `divide(a, b)`. L'aspect `LoggingAspect` applique les 5 types d'advices :
```java
@Before("metierMethods()")
@Around("metierMethods()")
@AfterReturning(pointcut = "metierMethods()", returning = "resultat")
@AfterThrowing(pointcut = "metierMethods()", throwing = "exception")
@After("metierMethods()")
```
- `process()` et `compute()` se terminent normalement : **AFTER RETURNING** est exécuté (avec le résultat 30.0 pour `compute`) ;
- `divide(10, 0)` lève une exception : **AFTER THROWING** est exécuté à la place ;
- **AFTER** et **AROUND** sont exécutés dans tous les cas.

![Advices Spring AOP](captures/spring-aop-advices.png)

*Figure 5 : Les 5 types d'advices avec Spring AOP*

### 5.3 Annotations personnalisées `@Log` et `@SecuredByAspect`
Au lieu de cibler les méthodes par leur nom, on crée des annotations qu'il suffit de placer sur les méthodes :
```java
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface SecuredByAspect {
    String[] roles();
}
```
```java
@Log
@SecuredByAspect(roles = {"USER", "ADMIN"})
public void process() { ... }

@Log
@SecuredByAspect(roles = {"ADMIN"})
public double compute(double a, double b) { ... }
```

- **`SecurityContext`** conserve l'utilisateur connecté et ses rôles ;
- **`SecurityAspect`** (`@Around("@annotation(securedByAspect)")`) autorise l'appel seulement si l'utilisateur a l'un des rôles demandés, sinon il lève une exception ;
- **`LogAnnotationAspect`** (`@Around("@annotation(...Log)")`) journalise et mesure les méthodes annotées `@Log` ;
- **`@Order(1)`** et **`@Order(2)`** garantissent que la sécurité est vérifiée **avant** la journalisation.

**Test :**
- `user1` (rôle USER) : `process()` est autorisé, `compute()` est refusé (rôle ADMIN requis) ;
- `admin` (rôles USER et ADMIN) : les deux méthodes sont autorisées.

![Annotations personnalisées](captures/spring-aop-annotations.png)

*Figure 6 : Contrôle d'accès par rôles avec @SecuredByAspect et journalisation avec @Log*

---

## 6. Comparaison : AspectJ vs Spring AOP

| Critère | AspectJ | Spring AOP |
|---|---|---|
| Tissage | À la compilation (`ajc`) | À l'exécution (proxies) |
| Outil nécessaire | Compilateur AspectJ (plugin Maven) | `spring-context` + `aspectjweaver` |
| Objets concernés | Toutes les classes | Uniquement les beans gérés par Spring |
| Join points | Méthodes, constructeurs, attributs, `main`… | Exécution de méthodes publiques des beans |
| Syntaxe | `.aj` native ou annotations `@Aspect` | Annotations `@Aspect` |
| Appel interne (`this.methode()`) | Intercepté | Non intercepté (passe à côté du proxy) |
| Performances | Plus rapide (code tissé directement) | Léger surcoût dû au proxy |
| Mise en place | Plus complexe | Simple dans une application Spring |

## 7. Conclusion

Ce TP a permis de mettre en pratique la programmation orientée aspect :
- avec **AspectJ**, les aspects ont été tissés à la compilation, aussi bien en syntaxe native `.aj` qu'avec des annotations. Ils ont permis d'ajouter la journalisation, l'authentification et un correctif du retrait **sans modifier le code métier** ;
- avec **Spring AOP**, les aspects ont été appliqués à l'exécution grâce aux proxies. Les 5 types d'advices ont été illustrés, ainsi que des annotations personnalisées (`@Log`, `@SecuredByAspect`) pour la journalisation et le contrôle d'accès par rôles.

L'AOP permet de séparer les préoccupations transversales du code métier. Le code devient plus lisible, plus modulaire et plus facile à maintenir.