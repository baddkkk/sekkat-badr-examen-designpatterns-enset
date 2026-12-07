package ma.enset.logistique.aspect;

import ma.enset.logistique.security.SessionUtilisateur;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;

@Aspect
public class SecurityAspect {

    @Around("execution(public void ma.enset.logistique.model.Expedition.expedier()) || " +
            "execution(public void ma.enset.logistique.model.Expedition.confirmerLivraison())")
    public Object controlerAcces(ProceedingJoinPoint pjp) throws Throwable {
        if (!SessionUtilisateur.estAgent()) {
            String utilisateur = SessionUtilisateur.getUtilisateur();
            String role = SessionUtilisateur.getRole() != null
                    ? SessionUtilisateur.getRole().name() : "INCONNU";
            System.out.printf("[SÉCURITÉ] Accès refusé à %s() — utilisateur='%s', rôle=%s. Rôle AGENT requis.%n",
                    pjp.getSignature().getName(), utilisateur, role);
            return null;
        }
        return pjp.proceed();
    }
}
