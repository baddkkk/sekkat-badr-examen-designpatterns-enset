package ma.enset.logistique.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;

/**
 * PATTERN AOP — Aspect de journalisation
 * Journalise tous les appels aux méthodes du modèle applicatif.
 * Consigne le nom de la méthode et l'issue (succès ou exception).
 */
@Aspect
public class LoggingAspect {

    /**
     * Pointcut : toutes les méthodes publiques dans les packages model, state,
     * strategy, adapter, decorator, observer.
     */
    @Pointcut("execution(public * ma.enset.logistique.model..*(..))   || " +
              "execution(public * ma.enset.logistique.state..*(..))   || " +
              "execution(public * ma.enset.logistique.strategy..*(..))|| " +
              "execution(public * ma.enset.logistique.adapter..*(..)) || " +
              "execution(public * ma.enset.logistique.decorator..(..))|| " +
              "execution(public * ma.enset.logistique.observer..(..)) ")
    public void modeleApplicatif() {}

    @Around("modeleApplicatif()")
    public Object journaliser(ProceedingJoinPoint pjp) throws Throwable {
        String methode = pjp.getSignature().toShortString();
        System.out.printf("[LOG] Appel → %s%n", methode);
        try {
            Object resultat = pjp.proceed();
            System.out.printf("[LOG] Succès ← %s%n", methode);
            return resultat;
        } catch (Throwable t) {
            System.out.printf("[LOG] Exception ← %s : %s%n", methode, t.getMessage());
            throw t;
        }
    }
}
