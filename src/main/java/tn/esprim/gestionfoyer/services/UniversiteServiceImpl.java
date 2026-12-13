package tn.esprim.gestionfoyer.services;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tn.esprim.gestionfoyer.entities.Foyer;
import tn.esprim.gestionfoyer.entities.Universite;
import tn.esprim.gestionfoyer.repositories.FoyerRepository;
import tn.esprim.gestionfoyer.repositories.UniversiteRepository;

import java.util.List;
@AllArgsConstructor
@Service
public class UniversiteServiceImpl implements IUniversiteService {


    private UniversiteRepository universiteRepository;
    private FoyerRepository foyerRepository;

    @Override
    public List<Universite> retrieveAllUniversites() {
        return universiteRepository.findAll();
    }

    @Override
    public Universite retrieveUniversite(Long universiteId) {
        return universiteRepository.findById(universiteId).get();
    }

    @Override
    public Universite addUniversite(Universite u) {
        return universiteRepository.save(u);
    }

    @Override
    public void removeUniversite(Long universiteId) {
        universiteRepository.deleteById(universiteId);
    }

    @Override
    public Universite modifyUniversite(Universite universite) {
        return universiteRepository.save(universite);
    }
   @Transactional
    @Override
    public Universite affecterFoyerAUniversite(Long idFoyer, String nomUniversite) {
        Foyer foyer = foyerRepository.findById(idFoyer).orElseThrow(()->new EntityNotFoundException("Foyer introuvable avec l'ID"+idFoyer));
        Universite universite = universiteRepository.findByNomUniversite(nomUniversite).orElseThrow(()-> new EntityNotFoundException("Universite introuvable avec le nom : "+nomUniversite));
        //verifier si l'association existe deja
        if(foyer.getUniversite() !=null){
            throw new IllegalStateException(
                    "le  foyer"+idFoyer + "est deja affecte à une universite.");
        }
        if(universite.getFoyer() !=null){
            throw new IllegalStateException("l'universite "+ nomUniversite+" a deja un foyer.");
        }
        //cote proprietaire(universite porte la F : c'est ce lui qui persiste l'association
        universite.setFoyer(foyer);
        //cote inverse(foyer, mappedBy ): coherence en memoire
        foyer.setUniversite(universite);
        //universiteRepository.save(universite);save() facultatif grace à transactional
        return universite;
    }
    @Transactional
    @Override
    public Universite desaffecterFoyerAUniversite(Long idUniversite) {
        Universite universite = universiteRepository.findById(idUniversite).orElseThrow(()-> new EntityNotFoundException("Universite introuvable avec l'id : "+idUniversite));
        if(universite.getFoyer() ==null){
            throw new IllegalStateException("Aucun foyer n'est actuellement associé à l'université "+ idUniversite);
        }
        universite.setFoyer(null);
        return universite;
    }
}
