package io.github.hichambenhsine.expedition.aspect;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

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

    private AuditLogService() {
    }

    public static void enregistrer(String methode, String issue) {
        String message = "[LOG] Méthode: " + methode + " | Issue: " + issue;
        ENTREES.add(new EntreeLog(LocalDateTime.now(), methode, issue, message));
    }

    public static List<EntreeLog> getEntrees() {
        synchronized (ENTREES) {
            return List.copyOf(ENTREES);
        }
    }

    public static void vider() {
        ENTREES.clear();
    }
}
