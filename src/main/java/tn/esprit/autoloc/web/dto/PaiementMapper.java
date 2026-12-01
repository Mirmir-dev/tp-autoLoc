package tn.esprit.autoloc.web.dto;

import org.mapstruct.Mapper;
import tn.esprit.autoloc.domain.Paiement;

import java.util.List;

@Mapper(componentModel = "spring", uses = {ContratMapper.class})
public interface PaiementMapper {
    PaiementDTO toDTO(Paiement paiement);

    Paiement fromDTO(PaiementDTO paiementDTO);

    List<PaiementDTO> toDTOList(List<Paiement> paiements);

    List<Paiement> fromDTOList(List<PaiementDTO> paiementDTOs);
}
