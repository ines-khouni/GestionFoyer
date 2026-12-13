package tn.esprim.gestionfoyer.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprim.gestionfoyer.entities.*;
import tn.esprim.gestionfoyer.repositories.BlocRepository;
import tn.esprim.gestionfoyer.repositories.ChambreRepository;
import tn.esprim.gestionfoyer.repositories.EtudiantRepository;
import tn.esprim.gestionfoyer.repositories.ReservationRepository;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class ReservationServiceImpl implements IReservationService {

    @Autowired
    private ChambreRepository chambreRepository;


    @Autowired
    private ReservationRepository reservationRepository;
    @Autowired
    private EtudiantRepository etudiantRepository;
    @Autowired
    private BlocRepository blocRepository;
    @Override
    public List<Reservation> retrieveAllReservations() {
        return reservationRepository.findAll();
    }

    @Override
    public Reservation retrieveReservation(String reservationId) {
        return reservationRepository.findById(reservationId).get();
    }

    @Override
    public Reservation addReservation(Reservation r) {
        return reservationRepository.save(r);
    }

    @Override
    public void removeReservation(String reservationId) {
        reservationRepository.deleteById(reservationId);
    }

    @Override
    public Reservation modifyReservation(Reservation reservation) {
        return reservationRepository.save(reservation);
    }

    @Transactional
    @Override
    public Reservation ajouterReservation(long idBloc, long cinEtudiant) {
        Bloc bloc = blocRepository.findById(idBloc)
                .orElseThrow(() -> new IllegalArgumentException("Bloc introuvable : " + idBloc));
        Etudiant etudiant = etudiantRepository.findByCin(cinEtudiant);
        if (etudiant == null) {
            throw new IllegalArgumentException("Etudiant introuvable : " + cinEtudiant);
        }
        final String anneUniversitaire = calculerAnneeUniversitaire(LocalDate.now());

        if (bloc.getChambres() == null || bloc.getChambres().isEmpty()) {
            throw new IllegalStateException("Aucune chambre dans ce bloc");
        }

        for (Chambre c : bloc.getChambres()) {
            if (c.getReservations() != null) {
                for (Reservation r : c.getReservations()) {
                    if (Boolean.TRUE.equals(r.getEstValide())
                            && anneUniversitaire.equals(r.getAnneUniversite())
                            && r.getEtudiants() != null
                            && r.getEtudiants().contains(etudiant)) {
                        throw new RuntimeException("l'etudiant a deja une reservation dans ce bloc a cette annee universitaire");
                    }
                }
            }
        }

        Chambre chambreDisponible = bloc.getChambres().stream()
                .filter(c -> nbPlacesOccupees(c, anneUniversitaire) < capacite(c.getTypeC()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Aucune chambre disponible dans ce bloc"));

        String numReservation = chambreDisponible.getNumeroChambre() + "-" + bloc.getNomBloc() + "-" + anneUniversitaire;
        Reservation reservation = reservationRepository.findById(numReservation).orElse(null);
        if (reservation == null) {
            reservation = new Reservation();
            reservation.setIdReservation(numReservation);
            reservation.setAnneUniversite(anneUniversitaire);
            reservation.setEstValide(true);
            reservation.setEtudiants(new ArrayList<>());
        } else {
            reservation.setEstValide(true);
            if (reservation.getEtudiants() == null) {
                reservation.setEtudiants(new ArrayList<>());
            }
        }
        reservation.getEtudiants().add(etudiant);
        reservation = reservationRepository.save(reservation);

        if (chambreDisponible.getReservations() == null) {
            chambreDisponible.setReservations(new ArrayList<>());
        }
        if (!chambreDisponible.getReservations().contains(reservation)) {
            chambreDisponible.getReservations().add(reservation);
            chambreRepository.save(chambreDisponible);
        }

        return reservation;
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


    @Transactional
    @Override
    public Reservation annulerReservation(long cinEtudiant) {
        Etudiant etudiant = etudiantRepository.findByCin(cinEtudiant);
        if(etudiant == null) {
            throw new IllegalArgumentException("Etudiant introuvable : "+cinEtudiant);
        }
        final String anneeUniversitaire = calculerAnneeUniversitaire(LocalDate.now());

        Reservation reservation = reservationRepository
                .findFirstByEtudiantsCinAndAnneUniversiteAndEstValideTrue(cinEtudiant, anneeUniversitaire)
                .orElseThrow(()->new IllegalStateException("Aucune reservation valide pour l'etudiant : "+cinEtudiant));

        reservation.getEtudiants().remove(etudiant);

        if(reservation.getEtudiants().isEmpty()){
            reservation.setEstValide(false);
            chambreRepository.findByReservationsIdReservation(reservation.getIdReservation())
                    .ifPresent(c -> c.getReservations().remove(reservation));
        }
        return reservationRepository.save(reservation);
    }

    @Override
    public List<Reservation> getReservationParAnneeUniversitaireEtNomUniversite(Date anneeUniversite, String nomUniversite) {
        LocalDate date = anneeUniversite.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        return reservationRepository.retrieveReservationParAnneeEtNomUniversite(calculerAnneeUniversitaire(date), nomUniversite);
    }

    private long nbPlacesOccupees(Chambre chambre, String anneeUniversitaire){
        return chambre.getReservations().stream()
                .filter(r -> anneeUniversitaire.equals(r.getAnneUniversite()) && Boolean.TRUE.equals(r.getEstValide()))
                .mapToLong(r -> r.getEtudiants().size())
                .sum();
    }
}
