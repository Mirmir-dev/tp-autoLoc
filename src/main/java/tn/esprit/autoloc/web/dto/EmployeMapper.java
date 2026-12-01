package tn.esprit.autoloc.web.dto;

import org.mapstruct.Mapper;
import tn.esprit.autoloc.domain.Employe;

import java.util.List;

@Mapper(componentModel = "spring", uses = {AgenceMapper.class})
public interface EmployeMapper {
    EmployeDTO toDTO(Employe employe);

    Employe fromDTO(EmployeDTO employeDTO);

    List<EmployeDTO> toDTOList(List<Employe> employes);

    List<Employe> fromDTOList(List<EmployeDTO> employeDTOs);
}
