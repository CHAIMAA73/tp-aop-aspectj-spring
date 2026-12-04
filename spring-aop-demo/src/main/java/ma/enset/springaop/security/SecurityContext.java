package ma.enset.springaop.security;

import java.util.Arrays;

public class SecurityContext {
    private static String username = "";
    private static String[] roles = {};

    public static void authenticate(String user, String password, String[] userRoles) {
        if ("1234".equals(password)) {
            username = user;
            roles = userRoles;
            System.out.println("[CONTEXTE] Utilisateur connecté : " + username
                    + " | Rôles : " + Arrays.toString(roles));
        } else {
            throw new RuntimeException("Authentification échouée pour " + user);
        }
    }

    public static boolean hasRole(String role) {
        for (String r : roles) {
            if (r.equals(role)) {
                return true;
            }
        }
        return false;
    }

    public static String getUsername() {
        return username;
    }
}