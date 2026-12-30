package esprit.tn.prefrance.services;

import esprit.tn.prefrance.entities.Parametre;
import esprit.tn.prefrance.repositories.IParameter;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ParametreService {

    private final IParameter parametreRepository;
    private final ValidationService validationService;

    public ParametreService(IParameter parametreRepository,
                           ValidationService validationService) {
        this.parametreRepository = parametreRepository;
        this.validationService = validationService;
    }

    public List<Parametre> obtenirTous() {
        return parametreRepository.findAll();
    }

    public Optional<Parametre> obtenirParId(String id) {
        return parametreRepository.findById(id);
    }

    public List<Parametre> obtenirParUtilisateur(String idUtilisateur) {
        return parametreRepository.findByIdUtilisateur(idUtilisateur);
    }

    public Parametre creer(Parametre parametre) {
        validationService.verifierUtilisateur(parametre.getIdUtilisateur());
        return parametreRepository.save(parametre);
    }

    public Optional<Parametre> modifier(String id, Parametre donnees) {
        return parametreRepository.findById(id).map(parametreExistant -> {
            parametreExistant.setIdUtilisateur(donnees.getIdUtilisateur());
            parametreExistant.setNom(donnees.getNom());
            parametreExistant.setValeur(donnees.getValeur());
            validationService.verifierUtilisateur(
                    parametreExistant.getIdUtilisateur());
            return parametreRepository.save(parametreExistant);
        });
    }

    public boolean supprimer(String id) {
        if (!parametreRepository.existsById(id)) {
            return false;
        }
        parametreRepository.deleteById(id);
        return true;
    }
}
