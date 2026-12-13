package tn.esprim.gestionfoyer.services;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import tn.esprim.gestionfoyer.entities.Chambre;
import tn.esprim.gestionfoyer.entities.TypeChambre;
import tn.esprim.gestionfoyer.repositories.ChambreRepository;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
public class ChambreServiceImpl implements IChambreService {
    @Autowired
    private ChambreRepository chambreRepository;


    @Override
    public List<Chambre> retrieveAllChambres() {
        return chambreRepository.findAll();
    }

    @Override
    public Chambre retrieveChambre(Long chambreId) {
        return chambreRepository.findById(chambreId).get();
    }

    @Override
    public Chambre addChambre(Chambre c) {
        return chambreRepository.save(c);
    }

    @Override
    public void removeChambre(Long chambreId) {
        chambreRepository.deleteById(chambreId);
    }

    @Override
    public Chambre modifyChambre(Chambre chambre) {
        return chambreRepository.save(chambre);
    }

    @Override
    public List<Chambre> getChambresParNomUniversite(String nomUniversite) {
        return chambreRepository.retrieveChmabreParNomUniversite(nomUniversite);
    }

    @Override
    public List<Chambre> getChambresNonReserveParNomUniversiteEtTypeChambre(String nomUniversite, TypeChambre type) {
        String anneeUniversitaire = calculerAnneeUniversitaire(LocalDate.now());
        List<Chambre> chambres = chambreRepository.findByBlocFoyerUniversiteNomUniversiteAndTypeC(nomUniversite, type);
        return chambres.stream()
                .filter(c -> c.getReservations() == null || c.getReservations().stream()
                        .noneMatch(r -> anneeUniversitaire.equals(r.getAnneUniversite())
                                && Boolean.TRUE.equals(r.getEstValide())))
                .toList();
    }

    @Scheduled(fixedRate = 300000)
    @Override
    public void pourcentageChambreParTypeChambre() {
        List<Chambre> chambres = chambreRepository.findAll();
        long total = chambres.size();
        log.info("Nombre total des chambre: {}", total);
        for (TypeChambre type : TypeChambre.values()) {
            long count = chambres.stream().filter(c -> c.getTypeC() == type).count();
            double pourcentage = total == 0 ? 0.0 : (count * 100.0) / total;
            log.info("Le pourcentage des chambres pour le type {} est égale à {}", type, pourcentage);
        }
    }

    @Scheduled(fixedRate = 300000)
    @Override
    public void nbPlacesDisponibleParChambreAnneeEnCours() {
        String anneeUniversitaire = calculerAnneeUniversitaire(LocalDate.now());
        List<Chambre> chambres = chambreRepository.findAll();
        for (Chambre c : chambres) {
            long capacite = capacite(c.getTypeC());
            long occupees = c.getReservations() == null ? 0 : c.getReservations().stream()
                    .filter(r -> anneeUniversitaire.equals(r.getAnneUniversite()) && Boolean.TRUE.equals(r.getEstValide()))
                    .mapToLong(r -> r.getEtudiants() == null ? 0 : r.getEtudiants().size())
                    .sum();
            long placesDisponibles = capacite - occupees;
            if (placesDisponibles <= 0) {
                log.info("La chambre {} {} est complete", c.getTypeC(), c.getNumeroChambre());
            } else {
                log.info("Le nombre de place disponible pour la chambre {} {} est {}", c.getTypeC(), c.getNumeroChambre(), placesDisponibles);
            }
        }
    }

    private long capacite(TypeChambre type) {
        return switch (type) {
            case SIMPLE -> 1;
            case DOUBLE -> 2;
            case TRIPLE -> 3;
        };
    }

    private String calculerAnneeUniversitaire(LocalDate date) {
        int debut = date.getMonthValue() >= 9 ? date.getYear() : date.getYear() - 1;
        return debut + "-" + (debut + 1);
    }
}
