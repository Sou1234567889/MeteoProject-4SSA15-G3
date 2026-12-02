package esprit.tn.prefrance.services;

import esprit.tn.prefrance.entities.PreferenceUtilisateur;
import esprit.tn.prefrance.repositories.IPreferenceUtilisateur;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PreferenceUtilisateurService {

    private final IPreferenceUtilisateur preferenceRepository;

    public PreferenceUtilisateurService(IPreferenceUtilisateur preferenceRepository) {
        this.preferenceRepository = preferenceRepository;
    }

    public List<PreferenceUtilisateur> obtenirTous() {
        return preferenceRepository.findAll();
    }

    public Optional<PreferenceUtilisateur> obtenirParId(String id) {
        return preferenceRepository.findById(id);
    }

    public List<PreferenceUtilisateur> obtenirParUtilisateur(String idUtilisateur) {
        return preferenceRepository.findByIdUtilisateur(idUtilisateur);
    }

    public PreferenceUtilisateur creer(PreferenceUtilisateur preference) {
        return preferenceRepository.save(preference);
    }

    public Optional<PreferenceUtilisateur> modifier(String id, PreferenceUtilisateur donnees) {
        return preferenceRepository.findById(id).map(preferenceExistante -> {
            preferenceExistante.setIdUtilisateur(donnees.getIdUtilisateur());
            preferenceExistante.setIdVille(donnees.getIdVille());
            preferenceExistante.setLangue(donnees.getLangue());
            preferenceExistante.setUnites(donnees.getUnites());
            return preferenceRepository.save(preferenceExistante);
        });
    }

    public boolean supprimer(String id) {
        if (!preferenceRepository.existsById(id)) {
            return false;
        }
        preferenceRepository.deleteById(id);
        return true;
    }
}
