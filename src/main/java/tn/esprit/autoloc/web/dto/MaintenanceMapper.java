package tn.esprit.autoloc.web.dto;

import org.mapstruct.Mapper;
import tn.esprit.autoloc.domain.Maintenance;

import java.util.List;

@Mapper(componentModel = "spring", uses = {VehiculeMapper.class})
public interface MaintenanceMapper {
    MaintenanceDTO toDTO(Maintenance maintenance);

    Maintenance fromDTO(MaintenanceDTO maintenanceDTO);

    List<MaintenanceDTO> toDTOList(List<Maintenance> maintenances);

    List<Maintenance> fromDTOList(List<MaintenanceDTO> maintenanceDTOs);
}
