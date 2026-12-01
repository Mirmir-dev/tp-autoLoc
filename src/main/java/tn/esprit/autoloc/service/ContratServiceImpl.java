package tn.esprit.autoloc.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.repository.IContratRepository;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ContratServiceImpl extends GenericServiceImpl<Contrat, Long> implements IContratService {

    private final IContratRepository contratRepository;

    public ContratServiceImpl(IContratRepository contratRepository) {
        super(contratRepository);
        this.contratRepository = contratRepository;
    }

    @Override
    protected String getEntityName() {
        return "Contrat";
    }

    @Override
    protected Long getId(Contrat entity) {
        return entity.getIdContrat();
    }

    @Override
    protected void setFields(Contrat source, Contrat target) {
        target.setDateSignature(source.getDateSignature());
        target.setMontantTotal(source.getMontantTotal());
        target.setValide(source.isValide());
        target.setReservation(source.getReservation());
    }

    @Override
    public boolean check(Contrat entity, boolean isNew) {
        if (entity == null) {
            return false;
        }
        return entity.getDateSignature() != null
                && entity.getMontantTotal() != null
                && entity.getMontantTotal().compareTo(BigDecimal.ZERO) > 0;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Contrat> findContratsAnneeEnCours() {
        return contratRepository.findContratsAnneeEnCours();
    }
}
