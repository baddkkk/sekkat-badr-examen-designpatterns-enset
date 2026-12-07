package ma.enset.logistique.security;


public class SessionUtilisateur {

    public enum Role {
        AGENT, CLIENT, ADMIN
    }

    private static final ThreadLocal<String> utilisateurCourant = new ThreadLocal<>();
    private static final ThreadLocal<Role>   roleCourant        = new ThreadLocal<>();

    public static void connecter(String utilisateur, Role role) {
        utilisateurCourant.set(utilisateur);
        roleCourant.set(role);
    }

    public static void deconnecter() {
        utilisateurCourant.remove();
        roleCourant.remove();
    }

    public static String getUtilisateur() {
        return utilisateurCourant.get();
    }

    public static Role getRole() {
        return roleCourant.get();
    }

    public static boolean estAgent() {
        return Role.AGENT.equals(roleCourant.get());
    }
}
