package io.github.hichambenhsine.expedition.security;

public final class ContexteSecurite {
    private static final ThreadLocal<Utilisateur> UTILISATEUR_COURANT = new ThreadLocal<>();

    private ContexteSecurite() {
    }

    public static void connecter(Utilisateur utilisateur) {
        UTILISATEUR_COURANT.set(utilisateur);
    }

    public static void deconnecter() {
        UTILISATEUR_COURANT.remove();
    }

    public static Utilisateur getUtilisateurCourant() {
        return UTILISATEUR_COURANT.get();
    }
}
