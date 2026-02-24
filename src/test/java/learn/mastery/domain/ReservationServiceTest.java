package learn.mastery.domain;

import learn.mastery.data.*;
import learn.mastery.models.Reservation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ReservationServiceTest {


    ReservationRepository reservationRepo;
    GuestRepository guestRepo;
    HostRepository hostRepo;
    ReservationService service;

    @BeforeEach
    void setUp() {
        reservationRepo = new ReservationDoubleRepository();
        guestRepo = new GuestDoubleRepository();
        hostRepo = new HostDoubleRepository();
        service = new ReservationService(reservationRepo, guestRepo, hostRepo);
    }

    @Test
    void shouldAdd() throws DataException {
        Reservation reservation = new Reservation("3edda6bc-ab95-49a8-8962-d50b53f84b15",
                0, LocalDate.of(3000,1, 1),
                LocalDate.of(3000,1, 2), 1,
                new BigDecimal("210.00"));
        assertTrue(service.add(reservation).isSuccess());
    }

    @Test
    void shouldGetByHostId() {
        assertEquals(2, service.getByHostId("3edda6bc-ab95-49a8-8962-d50b53f84b15").size());
    }

    @Test
    void shouldNotValidateNullResult() throws DataException {
        assertEquals("Nothing to save.", service.add(null).getErrorMessages().get(0));
    }

    @Test
    void shouldNotValidateInvalidGuestId() throws DataException {
        Reservation reservation = new Reservation("3edda6bc-ab95-49a8-8962-d50b53f84b15",
                0, LocalDate.of(3000,1, 1),
                LocalDate.of(3000,1, 2), 0,
                new BigDecimal("210.00"));
        assertEquals("Guest is required.", service.add(reservation).getErrorMessages().get(0));
    }

    @Test
    void shouldNotValidateNullHost() throws DataException {
        Reservation reservation = new Reservation(null,
                0, LocalDate.of(3000,1, 1),
                LocalDate.of(3000,1, 2), 1,
                new BigDecimal("210.00"));
        assertEquals("Host is required.", service.add(reservation).getErrorMessages().get(0));
    }

    @Test
    void shouldNotValidateNullStartDate() throws DataException {
        Reservation reservation = new Reservation("3edda6bc-ab95-49a8-8962-d50b53f84b15",
                0, null, LocalDate.of(3000,1, 2), 1,
                new BigDecimal("210.00"));
        assertEquals("Start date is required.", service.add(reservation).getErrorMessages().get(0));
    }

    @Test
    void shouldNotValidateNullEndDate() throws DataException {
        Reservation reservation = new Reservation("3edda6bc-ab95-49a8-8962-d50b53f84b15",
                0, LocalDate.of(3000,1, 1),
                null, 1, new BigDecimal("210.00"));
        assertEquals("End date is required.", service.add(reservation).getErrorMessages().get(0));
    }

    @Test
    void shouldNotValidateNonExistentGuest() throws DataException {
        Reservation reservation = new Reservation("3edda6bc-ab95-49a8-8962-d50b53f84b15",
                0, LocalDate.of(3000,1, 1),
                LocalDate.of(3000,1, 2), 9999,
                new BigDecimal("210.00"));
        assertEquals("Specified guest does not exist in repository.",
                service.add(reservation).getErrorMessages().get(0));
    }

    @Test
    void shouldNotValidateImproperDateOrder() throws DataException {
        Reservation reservation = new Reservation("3edda6bc-ab95-49a8-8962-d50b53f84b15",
                0, LocalDate.of(3000,1, 2),
                LocalDate.of(2999,1, 1), 1,
                new BigDecimal("210.00"));
        assertEquals("Start date must be before end date.",
                service.add(reservation).getErrorMessages().get(0));
    }

    @Test
    void shouldNotValidateOverlappingDates() throws DataException {
        Reservation r1 =new Reservation("3edda6bc-ab95-49a8-8962-d50b53f84b15",
                        0, LocalDate.of(2999,1, 7),
                        LocalDate.of(2999,1, 8), 1,
                        new BigDecimal("0.00"));
        Reservation r2 =new Reservation("3edda6bc-ab95-49a8-8962-d50b53f84b15",
                0, LocalDate.of(2998,12, 25),
                LocalDate.of(2999,1, 1), 1,
                new BigDecimal("0.00"));
        assertEquals("Reservation must not overlap with existing reservations.",
                service.add(r1).getErrorMessages().get(0));
        assertEquals("Reservation must not overlap with existing reservations.",
                service.add(r2).getErrorMessages().get(0));
    }

    @Test
    void shouldNotAddPastReservation() throws DataException {
        Reservation reservation = new Reservation("3edda6bc-ab95-49a8-8962-d50b53f84b15",
                0, LocalDate.of(1999,1, 1),
                LocalDate.of(1999,1, 2), 1,
                new BigDecimal("210.00"));
        assertEquals("Start date must be in the future.",
                service.add(reservation).getErrorMessages().get(0));
    }

    @Test
    void shouldNotValidateNonExistentHost() throws DataException {
        Reservation reservation = new Reservation("IDoNotExist",
                0, LocalDate.of(3000,1, 1),
                LocalDate.of(3000,1, 2), 1,
                new BigDecimal("210.00"));
        assertEquals("Specified host does not exist in repository.",
                service.add(reservation).getErrorMessages().get(0));
    }

    @Test
    void shouldDelete() throws DataException {
        assertTrue(service.delete("3edda6bc-ab95-49a8-8962-d50b53f84b15", 2).isSuccess());
    }

    @Test
    void shouldNotDeletePastReservation() throws DataException {
        assertEquals("Start date must be in the future.",
                service.delete("3edda6bc-ab95-49a8-8962-d50b53f84b27",
                        1).getErrorMessages().get(0));
    }

    @Test
    void shouldNotDeleteMissingId() throws DataException {
        assertEquals("Reservation was not found.",
                service.delete("3edda6bc-ab95-49a8-8962-d50b53f84b15", 5)
                .getErrorMessages().get(0));
    }

    @Test
    void shouldNotDeleteMissingHostId() throws DataException {
        assertEquals("Reservation was not found.", service.delete("nothinghere", 1)
                .getErrorMessages().get(0));
    }

    @Test
    void shouldNotUpdateToOverlappingDates() throws DataException {
        Reservation r1 = service.getByHostId("3edda6bc-ab95-49a8-8962-d50b53f84b15").get(1);
        r1.setStartDate(LocalDate.of(2999,1, 7));
        assertEquals("Reservation must not overlap with existing reservations.",
                service.update(r1).getErrorMessages().get(0));
    }

    @Test
    void shouldCorrectlyCalculateTotal() throws DataException {
        Reservation reservation = new Reservation("3edda6bc-ab95-49a8-8962-d50b53f84b15",
            1, LocalDate.of(2999,1, 1),
            LocalDate.of(2999,1, 7), 1,
            new BigDecimal("1500.00"));
        assertEquals(new BigDecimal("900.00"),
                service.recalculateReservationTotal(reservation));
    }
}