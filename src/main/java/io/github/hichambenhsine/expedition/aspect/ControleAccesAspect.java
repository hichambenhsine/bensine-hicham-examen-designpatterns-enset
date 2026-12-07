package io.github.hichambenhsine.expedition.aspect;

import io.github.hichambenhsine.expedition.security.AccesRefuseException;
import io.github.hichambenhsine.expedition.security.ContexteSecurite;
import io.github.hichambenhsine.expedition.security.Role;
import io.github.hichambenhsine.expedition.security.Utilisateur;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;

@Aspect
public class ControleAccesAspect {

    @Pointcut("execution(* io.github.hichambenhsine.expedition.model.Expedition.expedier(..))"
            + " || execution(* io.github.hichambenhsine.expedition.model.Expedition.confirmerLivraison(..))")
    public void operationsProtegees() {
    }

    @Before("operationsProtegees()")
    public void verifierAcces() {
        Utilisateur utilisateur = ContexteSecurite.getUtilisateurCourant();
        if (utilisateur == null || utilisateur.getRole() != Role.AGENT) {
            throw new AccesRefuseException("Accès refusé : rôle AGENT requis.");
        }
    }
}
