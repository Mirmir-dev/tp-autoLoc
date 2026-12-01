package tn.esprit.autoloc.web.dto;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import tn.esprit.autoloc.domain.Reservation;

import java.util.List;

@Mapper(componentModel = "spring", uses = {VehiculeMapper.class, ClientMapper.class})
public interface ReservationMapper {
    ReservationDTO toDTO(Reservation reservation);

    @Mapping(target = "contrat", ignore = true)
    Reservation fromDTO(ReservationDTO reservationDTO);

    List<ReservationDTO> toDTOList(List<Reservation> reservations);

    List<Reservation> fromDTOList(List<ReservationDTO> reservationDTOs);
}
