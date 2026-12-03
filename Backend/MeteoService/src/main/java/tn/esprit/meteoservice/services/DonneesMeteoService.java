package tn.esprit.meteoservice.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.meteoservice.entities.DonneesMeteo;
import tn.esprit.meteoservice.repositories.IDonneesMeteoRepository;
import tn.esprit.meteoservice.event.MeteoEvent;
import tn.esprit.meteoservice.producer.MeteoProducer;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DonneesMeteoService implements IDonneesMeteoService {

    private final IDonneesMeteoRepository repository;
    private final MeteoProducer meteoProducer;

    @Override
    public DonneesMeteo addDonneesMeteo(DonneesMeteo donnees) {

        DonneesMeteo saved = repository.save(donnees);

        publierEvenement(saved);

        return saved;
    }

    @Override
    public List<DonneesMeteo> getAllDonneesMeteo() {
        return repository.findAll();
    }

    @Override
    public DonneesMeteo getDonneesMeteoById(String id) {
        return repository.findById(id).orElse(null);
    }

    @Override
    public List<DonneesMeteo> getDonneesMeteoByVille(String idVille) {
        return repository.findByIdVille(idVille);
    }

    @Override
    public DonneesMeteo updateDonneesMeteo(
            String id, DonneesMeteo donnees) {

        if (repository.existsById(id)) {

            donnees.setId(id);

            DonneesMeteo updated = repository.save(donnees);

            publierEvenement(updated);

            return updated;
        }

        return null;
    }

    @Override
    public void deleteDonneesMeteo(String id) {
        repository.deleteById(id);
    }

    private void publierEvenement(DonneesMeteo donnees) {

        MeteoEvent event = new MeteoEvent(
                donnees.getIdVille(),
                donnees.getTemperature(),
                donnees.getHumidite(),
                donnees.getVitesseVent(),
                donnees.getCondition() != null
                        ? donnees.getCondition().name()
                        : null,
                donnees.getQualiteAir(),
                donnees.getUvIndex()
        );

        meteoProducer.envoyerMeteo(event);
    }
}