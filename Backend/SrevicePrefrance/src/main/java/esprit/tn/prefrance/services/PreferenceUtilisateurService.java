package esprit.tn.prefrance.services;
import esprit.tn.prefrance.entities.PreferenceUtilisateur;
import esprit.tn.prefrance.repositories.IPreferenceUtilisateur;
import esprit.tn.prefrance.event.PreferenceEvent;
import esprit.tn.prefrance.producer.PreferenceProducer;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PreferenceUtilisateurService {

    private final IPreferenceUtilisateur preferenceRepository;

    private final PreferenceProducer preferenceProducer;

    private final ValidationService validationService;

    public PreferenceUtilisateurService(
            IPreferenceUtilisateur preferenceRepository,
            PreferenceProducer preferenceProducer,
            ValidationService validationService) {

        this.preferenceRepository = preferenceRepository;
        this.preferenceProducer = preferenceProducer;
        this.validationService = validationService;
    }

    public List<PreferenceUtilisateur> obtenirTous() {
        return preferenceRepository.findAll();
    }

    public Optional<PreferenceUtilisateur> obtenirParId(
            String id) {

        return preferenceRepository.findById(id);
    }

    public List<PreferenceUtilisateur> obtenirParUtilisateur(
            String idUtilisateur) {

        return preferenceRepository
                .findByIdUtilisateur(idUtilisateur);
    }

    public PreferenceUtilisateur creer(
            PreferenceUtilisateur preference) {

        validationService.verifierUtilisateur(preference.getIdUtilisateur());
        validationService.verifierVille(preference.getIdVille());

        PreferenceUtilisateur saved =
                preferenceRepository.save(preference);

        publierPreference(
                saved,
                "Vos preferences ont ete creees"
        );

        return saved;
    }

    public Optional<PreferenceUtilisateur> modifier(
            String id,
            PreferenceUtilisateur donnees) {

        return preferenceRepository.findById(id)
                .map(preferenceExistante -> {

                    preferenceExistante.setIdUtilisateur(
                            donnees.getIdUtilisateur());

                    preferenceExistante.setIdVille(
                            donnees.getIdVille());

                    preferenceExistante.setLangue(
                            donnees.getLangue());

                    preferenceExistante.setUnites(
                            donnees.getUnites());

                    validationService.verifierUtilisateur(
                            preferenceExistante.getIdUtilisateur());
                    validationService.verifierVille(
                            preferenceExistante.getIdVille());

                    PreferenceUtilisateur saved =
                            preferenceRepository.save(
                                    preferenceExistante);

                    publierPreference(
                            saved,
                            "Vos preferences ont ete mises a jour"
                    );

                    return saved;
                });
    }

    public boolean supprimer(String id) {

        if (!preferenceRepository.existsById(id)) {
            return false;
        }

        preferenceRepository.deleteById(id);

        return true;
    }

    private void publierPreference(
            PreferenceUtilisateur preference,
            String message) {

        PreferenceEvent event = PreferenceEvent.builder()

                .idUtilisateur(
                        preference.getIdUtilisateur())

                .idVille(
                        preference.getIdVille())

                .langue(
                        java.util.Objects.toString(
                                preference.getLangue(), null))

                .unites(
                        java.util.Objects.toString(
                                preference.getUnites(), null))

                .message(message)

                .build();

        preferenceProducer.envoyerPreference(event);
    }
}