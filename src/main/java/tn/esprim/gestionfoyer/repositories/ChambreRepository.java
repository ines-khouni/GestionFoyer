package tn.esprim.gestionfoyer.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tn.esprim.gestionfoyer.entities.Chambre;
import tn.esprim.gestionfoyer.entities.TypeChambre;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChambreRepository extends JpaRepository<Chambre,Long> {
    List<Chambre> findAllByNumeroChambreIn(List<Long> numChambres);
    //ps pour les join et les tables dans jpa sql si dans la classe ils ya une liste  je fais join entre les deux tables , si juste un attribuut je fais tout simplement lappel avec son nom p.projetdtail.currentdate
    @Query("select c from Chambre c where c.bloc.foyer.universite.nomUniversite = :uni" )
    List<Chambre> retrieveChmabreParNomUniversite(@Param("uni") String nomUniversite);


    @Query(" select c from Chambre c where c.bloc.idBloc = :idB  and c.typeC = :typC")
    List<Chambre> retrieveChmabreParBlocAndType(@Param("idB") Long idBloc, @Param("typC") TypeChambre typeC);
    //keyword je cherche par bloc dans idbloc
    List<Chambre> findAllByBlocIdBlocAndTypeC( Long idBloc, TypeChambre typeC);


    Optional<Chambre> findByReservationsIdReservation(String idReservation);

    List<Chambre> findByBlocFoyerUniversiteNomUniversiteAndTypeC(String nomUniversite, TypeChambre type);
}


