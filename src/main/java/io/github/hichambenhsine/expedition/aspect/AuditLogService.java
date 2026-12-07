package io.github.hichambenhsine.expedition.aspect;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

public final class AuditLogService {
    public static final class EntreeLog {
        private final LocalDateTime dateHeure;
        private final String methode;
        private final String issue;
        private final String message;

        public EntreeLog(LocalDateTime dateHeure, String methode, String issue, String message) {
            this.dateHeure = dateHeure;
            this.methode = methode;
            this.issue = issue;
            this.message = message;
        }

        public LocalDateTime getDateHeure() {
            return dateHeure;
        }

        public String getMethode() {
            return methode;
        }

        public String getIssue() {
            return issue;
        }

        public String getMessage() {
            return message;
        }

        @Override
        public String toString() {
            return message;
        }
    }

    private static final List<EntreeLog> ENTREES = Collections.synchronizedList(new ArrayList<>());
    private static final List<Consumer<EntreeLog>> ECOUTEURS = new CopyOnWriteArrayList<>();

    private AuditLogService() {
    }

    public static void enregistrer(String methode, String issue) {
        String message = "[LOG] Méthode: " + methode + " | Issue: " + issue;
        EntreeLog entree = new EntreeLog(LocalDateTime.now(), methode, issue, message);
        ENTREES.add(entree);
        for (Consumer<EntreeLog> ecouteur : ECOUTEURS) {
            ecouteur.accept(entree);
        }
    }

    public static List<EntreeLog> getEntrees() {
        synchronized (ENTREES) {
            return List.copyOf(ENTREES);
        }
    }

    public static void ajouterEcouteur(Consumer<EntreeLog> ecouteur) {
        if (ecouteur != null) {
            ECOUTEURS.add(ecouteur);
        }
    }

    public static void retirerEcouteur(Consumer<EntreeLog> ecouteur) {
        ECOUTEURS.remove(ecouteur);
    }

    public static void vider() {
        ENTREES.clear();
    }
}
