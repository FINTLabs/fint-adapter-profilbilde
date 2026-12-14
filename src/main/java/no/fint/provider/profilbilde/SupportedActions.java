package no.fint.provider.profilbilde;

import no.fint.model.profilbilde.ProfilbildeActions;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;


@Component
public class SupportedActions extends AbstractSupportedActions {

    @PostConstruct
    public void addSupportedActions() {
        addAll(ProfilbildeActions.class);
    }

}
