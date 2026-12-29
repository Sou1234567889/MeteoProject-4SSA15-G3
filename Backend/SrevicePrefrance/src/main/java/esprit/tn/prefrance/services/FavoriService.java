package esprit.tn.prefrance.services;

import esprit.tn.prefrance.entities.Favori;
import esprit.tn.prefrance.repositories.IFavori;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class FavoriService {

    private final IFavori favoriRepository;
    private final ValidationService validationService;

    public FavoriService(IFavori favoriRepository,
                        ValidationService validationService) {
        this.favoriRepository = favoriRepository;
        this.validationService = validationService;
    }

    public List<Favori> obtenirTous() {
        return favoriRepository.findAll();
    }

    public Optional<Favori> obtenirParId(String id) {
        return favoriRepository.findById(id);
    }

    public List<Favori> obtenirParUtilisateur(String idUtilisateur) {
        return favoriRepository.findByIdUtilisateur(idUtilisateur);
    }

    public List<Favori> obtenirParVille(String idVille) {
        return favoriRepository.findByIdVille(idVille);
    }

    public Favori creer(Favori favori) {
        validationService.verifierUtilisateur(favori.getIdUtilisateur());
        validationService.verifierVille(favori.getIdVille());
        if (favori.getDateAjout() == null) {
            favori.setDateAjout(new Date());
        }
        return favoriRepository.save(favori);
    }

    public Optional<Favori> modifier(String id, Favori donnees) {
        return favoriRepository.findById(id).map(favoriExistant -> {
            favoriExistant.setIdUtilisateur(donnees.getIdUtilisateur());
            favoriExistant.setIdVille(donnees.getIdVille());
            if (donnees.getDateAjout() != null) {
                favoriExistant.setDateAjout(donnees.getDateAjout());
            }
            validationService.verifierUtilisateur(favoriExistant.getIdUtilisateur());
            validationService.verifierVille(favoriExistant.getIdVille());
            return favoriRepository.save(favoriExistant);
        });
    }

    public boolean supprimer(String id) {
        if (!favoriRepository.existsById(id)) {
            return false;
        }
        favoriRepository.deleteById(id);
        return true;
    }
}
