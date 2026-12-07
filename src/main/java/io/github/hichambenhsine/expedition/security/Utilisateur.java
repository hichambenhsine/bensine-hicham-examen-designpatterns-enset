package io.github.hichambenhsine.expedition.security;

public class Utilisateur {
    private final String nom;
    private final Role role;

    public Utilisateur(String nom, Role role) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom de l'utilisateur est obligatoire");
        }
        if (role == null) {
            throw new IllegalArgumentException("Le rôle de l'utilisateur est obligatoire");
        }
        this.nom = nom;
        this.role = role;
    }

    public String getNom() {
        return nom;
    }

    public Role getRole() {
        return role;
    }
}
