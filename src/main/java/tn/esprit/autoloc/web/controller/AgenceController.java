package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.repository.dto.AgenceVehiculeCountDTO;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.web.dto.AgenceDTO;
import tn.esprit.autoloc.web.dto.AgenceMapper;

import java.util.List;

@RestController
@RequestMapping("/agences")
@RequiredArgsConstructor
@Tag(name = "Agences", description = "Gestion des agences de location")
public class AgenceController {

    private final IAgenceService agenceService;
    private final AgenceMapper agenceMapper;

    @Operation(summary = "Lister toutes les agences")
    @ApiResponse(responseCode = "200", description = "Liste des agences récupérée avec succès")
    @GetMapping
    public List<AgenceDTO> findAll() {
        return agenceMapper.toDTOList(agenceService.findAll());
    }

    @Operation(summary = "Consulter une agence")
    @ApiResponse(responseCode = "200", description = "Agence trouvée")
    @ApiResponse(responseCode = "404", description = "Agence introuvable")
    @GetMapping("/{id}")
    public AgenceDTO findById(@Parameter(description = "Identifiant de l'agence") @PathVariable Long id) {
        return agenceMapper.toDTO(agenceService.findById(id));
    }

    @Operation(summary = "Simuler les tarifs des véhicules d'une agence")
    @ApiResponse(responseCode = "200", description = "Rapport de simulation généré avec succès")
    @ApiResponse(responseCode = "400", description = "Paramètres de simulation invalides")
    @ApiResponse(responseCode = "404", description = "Agence introuvable")
    @GetMapping("/{id}/simuler")
    public String simuler(
            @Parameter(description = "Identifiant de l'agence") @PathVariable Long id,
            @Parameter(description = "Nombre de jours de location") @RequestParam int nbJours,
            @Parameter(description = "Type d'offre (STANDARD, WEEKEND, LONGUE_DUREE)") @RequestParam VehiculeOffre offre) {
        return agenceService.simuler(id, nbJours, offre);
    }

    @Operation(summary = "Créer une agence")
    @ApiResponse(responseCode = "201", description = "Agence créée avec succès")
    @ApiResponse(responseCode = "400", description = "Données de l'agence invalides")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AgenceDTO create(@RequestBody AgenceDTO agenceDTO) {
        return agenceMapper.toDTO(agenceService.create(agenceMapper.fromDTO(agenceDTO)));
    }

    @Operation(summary = "Modifier une agence")
    @ApiResponse(responseCode = "200", description = "Agence modifiée avec succès")
    @ApiResponse(responseCode = "400", description = "Données de l'agence invalides")
    @ApiResponse(responseCode = "404", description = "Agence introuvable")
    @PutMapping("/{id}")
    public AgenceDTO update(
            @Parameter(description = "Identifiant de l'agence") @PathVariable Long id,
            @RequestBody AgenceDTO agenceDTO) {
        return agenceMapper.toDTO(agenceService.update(id, agenceMapper.fromDTO(agenceDTO)));
    }

    @Operation(summary = "Rechercher une agence par nom exact")
    @ApiResponse(responseCode = "200", description = "Agence trouvée")
    @ApiResponse(responseCode = "300", description = "Plusieurs agences trouvées avec ce nom")
    @ApiResponse(responseCode = "404", description = "Agence introuvable")
    @GetMapping("/nom")
    public AgenceDTO findByNom(@Parameter(description = "Nom exact de l'agence") @RequestParam String nom) {
        return agenceMapper.toDTO(agenceService.findByNom(nom));
    }

    @Operation(summary = "Rechercher les agences par partie de l'adresse")
    @ApiResponse(responseCode = "200", description = "Liste des agences correspondantes")
    @GetMapping("/adresse")
    public List<AgenceDTO> findByAdresse(@Parameter(description = "Partie de l'adresse") @RequestParam String adresse) {
        return agenceMapper.toDTOList(agenceService.findByAdresseContaining(adresse));
    }

    @Operation(summary = "Lister les agences avec leur nombre de véhicules")
    @ApiResponse(responseCode = "200", description = "Liste des agences avec le nombre de véhicules")
    @GetMapping("/vehicules-count")
    public List<AgenceVehiculeCountDTO> findAgencesWithVehiculeCount() {
        return agenceService.findAgencesWithVehiculeCount();
    }

    @Operation(summary = "Supprimer une agence")
    @ApiResponse(responseCode = "204", description = "Agence supprimée avec succès")
    @ApiResponse(responseCode = "404", description = "Agence introuvable")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@Parameter(description = "Identifiant de l'agence") @PathVariable Long id) {
        agenceService.deleteById(id);
    }
}
