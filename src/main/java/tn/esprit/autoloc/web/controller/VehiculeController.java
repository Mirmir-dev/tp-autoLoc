package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.dto.VehiculeDTO;
import tn.esprit.autoloc.web.dto.VehiculeMapper;

import java.util.List;

@RestController
@RequestMapping("/vehicules")
@RequiredArgsConstructor
@Tag(name = "Véhicules", description = "Gestion des véhicules")
public class VehiculeController {

    private final IVehiculeService vehiculeService;
    private final VehiculeMapper vehiculeMapper;

    @Operation(summary = "Lister tous les véhicules")
    @ApiResponse(responseCode = "200", description = "Liste des véhicules récupérée avec succès")
    @GetMapping
    public List<VehiculeDTO> findAll() {
        return vehiculeMapper.toDTOList(vehiculeService.findAll());
    }

    @Operation(summary = "Consulter un véhicule")
    @ApiResponse(responseCode = "200", description = "Véhicule trouvé")
    @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
    @GetMapping("/{id}")
    public VehiculeDTO findById(@Parameter(description = "Identifiant du véhicule") @PathVariable Long id) {
        return vehiculeMapper.toDTO(vehiculeService.findById(id));
    }

    @Operation(summary = "Créer un véhicule")
    @ApiResponse(responseCode = "201", description = "Véhicule créé avec succès")
    @ApiResponse(responseCode = "400", description = "Données du véhicule invalides")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VehiculeDTO create(@Valid @RequestBody VehiculeDTO vehiculeDTO) {
        return vehiculeMapper.toDTO(vehiculeService.create(vehiculeMapper.fromDTO(vehiculeDTO)));
    }

    @Operation(summary = "Modifier un véhicule")
    @ApiResponse(responseCode = "200", description = "Véhicule modifié avec succès")
    @ApiResponse(responseCode = "400", description = "Données du véhicule invalides")
    @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
    @PutMapping("/{id}")
    public VehiculeDTO update(
            @Parameter(description = "Identifiant du véhicule") @PathVariable Long id,
            @Valid @RequestBody VehiculeDTO vehiculeDTO) {
        return vehiculeMapper.toDTO(vehiculeService.update(id, vehiculeMapper.fromDTO(vehiculeDTO)));
    }

    @Operation(summary = "Supprimer un véhicule")
    @ApiResponse(responseCode = "204", description = "Véhicule supprimé avec succès")
    @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@Parameter(description = "Identifiant du véhicule") @PathVariable Long id) {
        vehiculeService.deleteById(id);
    }

    @Operation(summary = "Désaffecter un véhicule (retirer son agence)")
    @ApiResponse(responseCode = "200", description = "Véhicule désaffecté")
    @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
    @PutMapping("/{id}/desaffecter")
    public VehiculeDTO desaffecter(@Parameter(description = "Identifiant du véhicule") @PathVariable Long id) {
        return vehiculeMapper.toDTO(vehiculeService.desaffecter(id));
    }

    @Operation(summary = "Affecter une agence à un véhicule")
    @ApiResponse(responseCode = "200", description = "Agence affectée")
    @ApiResponse(responseCode = "404", description = "Véhicule ou agence introuvable")
    @PutMapping("/{vehiculeId}/agence/{agenceId}")
    public VehiculeDTO affecterAgence(
            @Parameter(description = "Identifiant du véhicule") @PathVariable Long vehiculeId,
            @Parameter(description = "Identifiant de l'agence") @PathVariable Long agenceId) {
        return vehiculeMapper.toDTO(vehiculeService.affecterAgence(vehiculeId, agenceId));
    }

    @Operation(summary = "Lister les véhicules dont le tarif journalier est supérieur ou égal à une valeur donnée (tri décroissant)")
    @ApiResponse(responseCode = "200", description = "Liste des véhicules récupérée avec succès")
    @GetMapping("/tarif-min")
    public List<VehiculeDTO> findByTarifMin(@Parameter(description = "Tarif journalier minimum") @RequestParam Double tarif) {
        return vehiculeMapper.toDTOList(vehiculeService.findByTarifJournalierGreaterThanEqual(tarif));
    }

    @Operation(summary = "Rechercher un véhicule par immatriculation")
    @ApiResponse(responseCode = "200", description = "Véhicule trouvé")
    @ApiResponse(responseCode = "300", description = "Plusieurs véhicules trouvés avec cette immatriculation")
    @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
    @GetMapping("/immatriculation")
    public VehiculeDTO findByImmatriculation(@Parameter(description = "Immatriculation du véhicule") @RequestParam String immatriculation) {
        return vehiculeMapper.toDTO(vehiculeService.findByImmatriculation(immatriculation));
    }

    @Operation(summary = "Lister les véhicules dont l'effectif de l'agence est supérieur ou égal à un nombre donné")
    @ApiResponse(responseCode = "200", description = "Liste des véhicules récupérée avec succès")
    @GetMapping("/agence-effectif-min")
    public List<VehiculeDTO> findByAgenceEffectifMin(@Parameter(description = "Effectif minimum de l'agence") @RequestParam Integer effectif) {
        return vehiculeMapper.toDTOList(vehiculeService.findByAgenceEffectifMin(effectif));
    }

    @Operation(summary = "Lister les marques distinctes des véhicules")
    @ApiResponse(responseCode = "200", description = "Liste des marques récupérée avec succès")
    @GetMapping("/marques")
    public List<String> findAllMarques() {
        return vehiculeService.findAllMarques();
    }

    @Operation(summary = "Lister les véhicules dont le tarif journalier est supérieur à la moyenne (tri décroissant)")
    @ApiResponse(responseCode = "200", description = "Liste des véhicules récupérée avec succès")
    @GetMapping("/tarif-superieur-moyenne")
    public List<VehiculeDTO> findVehiculesTarifSuperieurMoyenne() {
        return vehiculeMapper.toDTOList(vehiculeService.findVehiculesTarifSuperieurMoyenne());
    }

    @Operation(summary = "Ajouter un véhicule par défaut avec la date en cours dans l'immatriculation")
    @ApiResponse(responseCode = "201", description = "Véhicule par défaut créé avec succès")
    @PostMapping("/defaut")
    @ResponseStatus(HttpStatus.CREATED)
    public VehiculeDTO ajouterVehiculeParDefaut() {
        return vehiculeMapper.toDTO(vehiculeService.ajouterVehiculeParDefaut());
    }

    @Operation(summary = "Affecter un équipement à un véhicule")
    @ApiResponse(responseCode = "200", description = "Équipement affecté")
    @ApiResponse(responseCode = "404", description = "Véhicule ou équipement introuvable")
    @PutMapping("/{vehiculeId}/equipements/{equipementId}")
    public VehiculeDTO affecterEquipement(
            @Parameter(description = "Identifiant du véhicule") @PathVariable Long vehiculeId,
            @Parameter(description = "Identifiant de l'équipement") @PathVariable Long equipementId) {
        return vehiculeMapper.toDTO(vehiculeService.affecterEquipement(vehiculeId, equipementId));
    }
}
