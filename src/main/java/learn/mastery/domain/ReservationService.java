package learn.mastery.domain;

import learn.mastery.data.DataException;
import learn.mastery.data.GuestRepository;
import learn.mastery.data.HostRepository;
import learn.mastery.data.ReservationRepository;
import learn.mastery.models.Host;
import learn.mastery.models.Reservation;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final GuestRepository guestRepository;
    private final HostRepository hostRepository;

    public ReservationService(ReservationRepository reservationRepository,
                              GuestRepository guestRepository,
                              HostRepository hostRepository) {
        this.reservationRepository = reservationRepository;
        this.guestRepository = guestRepository;
        this.hostRepository = hostRepository;
    }

    public Result<Reservation> add(Reservation reservation) throws DataException {
        Result<Reservation> result = validate(reservation);
        if (!result.isSuccess()) { return result; }
        if (result.isSuccess()) {
            result.setPayload(reservationRepository.add(reservation));
        }
        return result;
    }

    public List<Reservation> getByHostId(String hostId) {
        return reservationRepository.getByHostId(hostId);
    }

    public Result<Reservation> update(Reservation reservation) throws DataException {
        Result<Reservation> result = new Result<>();
        boolean updated = false;
        List<Reservation> reservations =
                reservationRepository.getByHostId(reservation.getHostId());
        for (Reservation r : reservations) {
            if (r.getId() == reservation.getId()) {
                if (r.getStartDate().isBefore(LocalDate.now())) {
                    result.addErrorMessage("Only future reservations may be edited.");
                    return result;
                }
                result = validate(reservation, result);
                if (!result.isSuccess()) { return result; }
                if (reservation.getId() != r.getId() ||
                        !reservation.getHostId().equals(r.getHostId()) ||
                        reservation.getGuestId() != r.getGuestId()) {
                    result.addErrorMessage("Only start and end date can be edited.");
                    return result;
                }
                reservation.setTotal(this.recalculateReservationTotal(reservation));
                reservationRepository.update(reservation);
                updated = true;
                break;
            }
        }
        if (!updated) {
            result.addErrorMessage("Reservation not found.");
        }
        return result;
    }

    public Result<Reservation> delete(String hostId, int reservationId) throws DataException {
        Result<Reservation> result = new Result<>();
        Reservation reservation = reservationRepository.getByHostId(hostId).stream()
                .filter(r -> r.getId() == reservationId)
                .findFirst()
                .orElse(null);
        if (reservation == null) {
            result.addErrorMessage("Reservation was not found.");
            return result;
        }
        // The start date must not be in the past.
        if (!reservation.getStartDate().isAfter(LocalDate.now())) {
            result.addErrorMessage("Start date must be in the future.");
        }
        if (result.isSuccess()) {
            reservationRepository.delete(hostId, reservationId);
        }
        return result;
    }

    public BigDecimal recalculateReservationTotal(Reservation reservation) {
        BigDecimal total = new BigDecimal("0.0");
        Host host = hostRepository.getById(reservation.getHostId());
        for (LocalDate date = reservation.getStartDate(); date.isBefore(reservation.getEndDate()); date = date.plusDays(1)) {
            if (date.getDayOfWeek() == DayOfWeek.SATURDAY || date.getDayOfWeek() == DayOfWeek.SUNDAY) {
                total = total.add(host.getWeekendRate());
            } else {
                total = total.add(host.getStandardRate());
            }
        }
        return total;
    }

    private Result<Reservation> validate(Reservation reservation) {
        return validate(reservation, new Result<>());
    }

    private Result<Reservation> validate(Reservation reservation, Result<Reservation> result) {
        Result<Reservation> newResult = new Result<>(result);
        // Guest, host, and start and end dates are required.
        newResult = validateNulls(reservation, new Result<>());
        if (!newResult.isSuccess()) { return newResult; }
        newResult = validateHostAndGuest(reservation, newResult);
        newResult = validateDates(reservation, newResult);
        return newResult;
    }

    private Result<Reservation> validateHostAndGuest(Reservation reservation, Result<Reservation> result) {
        Result<Reservation> newResult = new Result<>(result);
        newResult.setPayload(reservation);
        if (guestRepository.getById(reservation.getGuestId()) == null) {
            newResult.addErrorMessage("Specified guest does not exist in repository.");
        }
        if (hostRepository.getById(reservation.getHostId()) == null) {
            newResult.addErrorMessage("Specified host does not exist in repository.");
        }
        return newResult;
    }

    private Result<Reservation> validateDates(Reservation reservation, Result<Reservation> result) {
        Result<Reservation> newResult = new Result<>(result);
        newResult.setPayload(reservation);
        // The start date must come before the end date.
        if (!reservation.getStartDate().isBefore(reservation.getEndDate())) {
            newResult.addErrorMessage("Start date must be before end date.");
        }
        // The start date must be in the future.
        if (reservation.getStartDate().isBefore(LocalDate.now())) {
            newResult.addErrorMessage("Start date must be in the future.");
        }
        // The reservation may never overlap existing reservation dates.
        for (Reservation existingReservation : reservationRepository.getByHostId(reservation.getHostId())) {
            boolean c1 = !reservation.getStartDate().isAfter(existingReservation.getStartDate()) && !existingReservation.getStartDate().isAfter(reservation.getEndDate());
            boolean c2 = !reservation.getStartDate().isAfter(existingReservation.getEndDate()) && !existingReservation.getEndDate().isAfter(reservation.getEndDate());
            boolean c3 = !existingReservation.getStartDate().isAfter(reservation.getStartDate()) && !reservation.getStartDate().isAfter(existingReservation.getEndDate());
            boolean c4 = !existingReservation.getStartDate().isAfter(reservation.getEndDate()) && !reservation.getEndDate().isAfter(existingReservation.getEndDate());
            if (reservation.getId() != existingReservation.getId() && (
                    (!reservation.getStartDate().isAfter(existingReservation.getStartDate()) && !existingReservation.getStartDate().isAfter(reservation.getEndDate())) ||
                            (!reservation.getStartDate().isAfter(existingReservation.getEndDate()) && !existingReservation.getEndDate().isAfter(reservation.getEndDate())) ||
                            (!existingReservation.getStartDate().isAfter(reservation.getStartDate()) && !reservation.getStartDate().isAfter(existingReservation.getEndDate())) ||
                            (!existingReservation.getStartDate().isAfter(reservation.getEndDate()) && !reservation.getEndDate().isAfter(existingReservation.getEndDate())))) {
                newResult.addErrorMessage("Reservation must not overlap with existing reservations.");
                break;
            }
        }
        return newResult;
    }

    private Result<Reservation> validateNulls(Reservation reservation, Result<Reservation> result) {
        // Guest, host, and start and end dates are required.
        Result<Reservation> newResult = new Result<>(result);
        if (reservation == null) {
            newResult.addErrorMessage("Nothing to save.");
            return newResult;
        }
        newResult.setPayload(reservation);

        if (reservation.getGuestId() <= 0) {
            newResult.addErrorMessage("Guest is required.");
        }
        if (reservation.getHostId() == null) {
            newResult.addErrorMessage("Host is required.");
        }
        if (reservation.getStartDate() == null) {
            newResult.addErrorMessage("Start date is required.");
        }
        if (reservation.getEndDate() == null) {
            newResult.addErrorMessage("End date is required.");
        }
        return newResult;
    }
}
