package tn.esprim.gestionfoyer.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tn.esprim.gestionfoyer.entities.Reservation;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation,String> {
    Optional<Reservation> findFirstByEtudiantsCinAndAnneUniversiteAndEstValideTrue(Long cin, String anneUniversite);

    @Query("select r from Chambre c join c.reservations r where c.bloc.foyer.universite.nomUniversite = :uni and r.anneUniversite = :annee")
    List<Reservation> retrieveReservationParAnneeEtNomUniversite(@Param("annee") String anneUniversite, @Param("uni") String nomUniversite);
}
