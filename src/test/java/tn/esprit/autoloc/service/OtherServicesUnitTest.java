package tn.esprit.autoloc.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.enums.RoleEmploye;
import tn.esprit.autoloc.domain.enums.StatutReservation;
import tn.esprit.autoloc.repository.IClientRepository;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IEmployeRepository;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.repository.IMaintenanceRepository;
import tn.esprit.autoloc.repository.IPaiementRepository;
import tn.esprit.autoloc.repository.IReservationRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OtherServicesUnitTest {

    @Mock
    private IClientRepository clientRepository;

    @Mock
    private IContratRepository contratRepository;

    @Mock
    private IEmployeRepository employeRepository;

    @Mock
    private IEquipementRepository equipementRepository;

    @Mock
    private IMaintenanceRepository maintenanceRepository;

    @Mock
    private IPaiementRepository paiementRepository;

    @Mock
    private IReservationRepository reservationRepository;

    @Test
    void clientService_shouldCoverCrudAndCheck() {
        ClientServiceImpl service = new ClientServiceImpl(clientRepository);
        Client client = new Client();
        client.setNom("Ben Ali");
        client.setPrenom("Sami");
        client.setEmail("sami@example.com");
        client.setTelephone("22000000");
        client.setNumPermis("P123");
        client.setDateInscription(LocalDate.of(2026, 1, 1));

        when(clientRepository.save(any(Client.class))).thenAnswer(inv -> inv.getArgument(0));
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));

        assertThat(service.create(client)).isSameAs(client);
        assertThat(service.update(1L, client)).isSameAs(client);
        assertThat(service.check(null, true)).isFalse();
        assertThat(service.check(new Client(), true)).isFalse();
    }

    @Test
    void contratService_shouldCoverCrudCheckAndQuery() {
        ContratServiceImpl service = new ContratServiceImpl(contratRepository);
        Contrat contrat = new Contrat();
        contrat.setDateSignature(LocalDate.of(2026, 5, 1));
        contrat.setMontantTotal(BigDecimal.valueOf(500));
        contrat.setValide(true);

        when(contratRepository.save(any(Contrat.class))).thenAnswer(inv -> inv.getArgument(0));
        when(contratRepository.findById(1L)).thenReturn(Optional.of(contrat));
        when(contratRepository.findContratsAnneeEnCours()).thenReturn(List.of(contrat));

        assertThat(service.create(contrat)).isSameAs(contrat);
        assertThat(service.update(1L, contrat)).isSameAs(contrat);
        assertThat(service.findContratsAnneeEnCours()).containsExactly(contrat);
        assertThat(service.check(null, true)).isFalse();

        Contrat zeroMontant = new Contrat();
        zeroMontant.setDateSignature(LocalDate.of(2026, 5, 1));
        zeroMontant.setMontantTotal(BigDecimal.ZERO);
        assertThat(service.check(zeroMontant, true)).isFalse();
    }

    @Test
    void employeService_shouldCoverCrudAndCheck() {
        EmployeServiceImpl service = new EmployeServiceImpl(employeRepository);
        Employe employe = new Employe();
        employe.setNom("Trabelsi");
        employe.setPrenom("Amine");
        employe.setRole(RoleEmploye.AGENT);

        when(employeRepository.save(any(Employe.class))).thenAnswer(inv -> inv.getArgument(0));
        when(employeRepository.findById(1L)).thenReturn(Optional.of(employe));

        assertThat(service.create(employe)).isSameAs(employe);
        assertThat(service.update(1L, employe)).isSameAs(employe);
        assertThat(service.check(null, true)).isFalse();
        assertThat(service.check(new Employe(), true)).isFalse();
    }

    @Test
    void equipementService_shouldCoverCrudAndCheck() {
        EquipementServiceImpl service = new EquipementServiceImpl(equipementRepository);
        Equipement equipement = new Equipement();
        equipement.setLibelle("GPS");

        when(equipementRepository.save(any(Equipement.class))).thenAnswer(inv -> inv.getArgument(0));
        when(equipementRepository.findById(1L)).thenReturn(Optional.of(equipement));

        assertThat(service.create(equipement)).isSameAs(equipement);
        assertThat(service.update(1L, equipement)).isSameAs(equipement);
        assertThat(service.check(null, true)).isFalse();
        assertThat(service.check(new Equipement(), true)).isFalse();
    }

    @Test
    void maintenanceService_shouldCoverCrudAndCheck() {
        MaintenanceServiceImpl service = new MaintenanceServiceImpl(maintenanceRepository);
        Maintenance maintenance = new Maintenance();
        maintenance.setDateDebut(LocalDate.of(2026, 6, 1));
        maintenance.setDateFin(LocalDate.of(2026, 6, 3));
        maintenance.setDescription("Vidange");

        when(maintenanceRepository.save(any(Maintenance.class))).thenAnswer(inv -> inv.getArgument(0));
        when(maintenanceRepository.findById(1L)).thenReturn(Optional.of(maintenance));

        assertThat(service.create(maintenance)).isSameAs(maintenance);
        assertThat(service.update(1L, maintenance)).isSameAs(maintenance);
        assertThat(service.check(null, true)).isFalse();

        Maintenance openEnded = new Maintenance();
        openEnded.setDateDebut(LocalDate.of(2026, 6, 1));
        openEnded.setDescription("Inspection");
        assertThat(service.check(openEnded, true)).isTrue();

        Maintenance invalidDates = new Maintenance();
        invalidDates.setDateDebut(LocalDate.of(2026, 6, 5));
        invalidDates.setDateFin(LocalDate.of(2026, 6, 1));
        invalidDates.setDescription("Erreur");
        assertThat(service.check(invalidDates, true)).isFalse();
    }

    @Test
    void paiementService_shouldCoverReadOperations() {
        PaiementServiceImpl service = new PaiementServiceImpl(paiementRepository);
        Paiement paiement = new Paiement();
        when(paiementRepository.findById(1L)).thenReturn(Optional.of(paiement));
        when(paiementRepository.findAll()).thenReturn(List.of(paiement));

        assertThat(service.findById(1L)).isSameAs(paiement);
        assertThat(service.findAll()).containsExactly(paiement);
        assertThatThrownBy(() -> service.findById(null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void reservationService_shouldCoverCrudAndCheck() {
        ReservationServiceImpl service = new ReservationServiceImpl(reservationRepository);
        Reservation reservation = new Reservation();
        reservation.setDateDebut(LocalDate.of(2026, 7, 1));
        reservation.setDateFin(LocalDate.of(2026, 7, 5));
        reservation.setStatut(StatutReservation.CONFIRMEE);

        when(reservationRepository.save(any(Reservation.class))).thenAnswer(inv -> inv.getArgument(0));
        when(reservationRepository.findById(1)).thenReturn(Optional.of(reservation));

        assertThat(service.create(reservation)).isSameAs(reservation);
        assertThat(service.update(1, reservation)).isSameAs(reservation);
        assertThat(service.check(null, true)).isFalse();

        Reservation invalidDates = new Reservation();
        invalidDates.setDateDebut(LocalDate.of(2026, 7, 5));
        invalidDates.setDateFin(LocalDate.of(2026, 7, 1));
        invalidDates.setStatut(StatutReservation.EN_ATTENTE);
        assertThat(service.check(invalidDates, true)).isFalse();
    }
}
