package tn.esprim.gestionfoyer.services;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tn.esprim.gestionfoyer.entities.Bloc;
import tn.esprim.gestionfoyer.entities.Chambre;
import tn.esprim.gestionfoyer.repositories.BlocRepository;
import tn.esprim.gestionfoyer.repositories.ChambreRepository;

import java.util.HashSet;
import java.util.List;

@Service
public class BlocServiceImpl implements IBlocService {

    @Autowired
    private BlocRepository blocRepository;
    @Autowired
    private ChambreRepository chambreRepository;
    @Override
    public List<Bloc> retrieveAllBlocs() {
        return blocRepository.findAll();
    }

    @Override
    public Bloc retrieveBloc(Long blocId) {
        return blocRepository.findById(blocId).get();
    }

    @Override
    public Bloc addBloc(Bloc b) {
        return blocRepository.save(b);
    }

    @Override
    public void removeBloc(Long blocId) {
        blocRepository.deleteById(blocId);
    }

    @Override
    public Bloc modifyBloc(Bloc bloc) {
        return blocRepository.save(bloc);
    }
    @Transactional
    @Override
    public Bloc affecterChambresABloc(List<Long> numChambre, Long blocId) {
        Bloc bloc = blocRepository.findById(blocId).orElseThrow(()->new EntityNotFoundException("Bloc introuvable : "+blocId));
        List<Chambre> chambres=chambreRepository.findAllByNumeroChambreIn((numChambre));
        if(chambres.size()!= new HashSet<>(numChambre).size()){
            throw new IllegalStateException("Une ou plusieurs chambres introuvable : ");
        }
        for (Chambre chambre : chambres) {
            if(chambre.getBloc() != null && !chambre.getBloc().getIdBloc().equals(blocId)){
                throw new IllegalStateException("La chambre :"+chambre.getNumeroChambre()+"est deja affecte à un autre bloc");
            }
        }
        for (Chambre chambre : chambres){chambre.setBloc(bloc);}


        return bloc;
    }
}
