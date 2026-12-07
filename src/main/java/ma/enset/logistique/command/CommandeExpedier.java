package ma.enset.logistique.command;

import ma.enset.logistique.model.Expedition;

public class CommandeExpedier implements CommandeExpedition {

    private final Expedition expedition;

    public CommandeExpedier(Expedition expedition) {
        this.expedition = expedition;
    }

    @Override
    public void executer() {
        expedition.expedier();
    }

    @Override
    public String description() {
        return "Expédier : " + expedition.getId();
    }
}
