package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tn.esprit.autoloc.domain.enums.CategorieVehicule;
import tn.esprit.autoloc.domain.enums.StatutVehicule;

import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VehiculeDTO {

    private Long idVehicule;

    @NotNull(message = "L'immatriculation ne doit pas être nulle")
    @NotBlank(message = "L'immatriculation est obligatoire et ne doit pas être vide")
    @Size(min = 3, max = 20, message = "L'immatriculation doit contenir entre 3 et 20 caractères")
    private String immatriculation;

    private String marque;
    private String modele;
    private CategorieVehicule categorie;
    private Double tarifJournalier;
    private StatutVehicule statut;
    private AgenceDTO agence;
    private Set<EquipementDTO> equipement;

}
