package learn.mastery.ui;

import learn.mastery.data.DataException;
import learn.mastery.domain.GuestService;
import learn.mastery.domain.HostService;
import learn.mastery.domain.ReservationService;
import learn.mastery.domain.Result;
import learn.mastery.models.Guest;
import learn.mastery.models.Host;
import learn.mastery.models.Reservation;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class Controller {

    private final HostService hostService;
    private final GuestService guestService;
    private final ReservationService reservationService;
    private final View view;

    public Controller(HostService hostService, GuestService guestService,
                      ReservationService reservationService, View view) {
        this.hostService = hostService;
        this.guestService = guestService;
        this.reservationService = reservationService;
        this.view = view;
    }

    public void run() {
        view.displayHeader("Welcome to \"Home-Away\"!");
        try {
            runAppLoop();
        } catch (DataException ex) {
            view.displayException(ex);
        }
        view.displayHeader("Goodbye.");
    }

    private void runAppLoop() throws DataException {
        MainMenuOption option;
        do {
            option = view.selectMainMenuOption();
            switch (option) {
                case VIEW_RESERVATIONS_FOR_HOST:
                    viewReservationsForHostWithPrompt();
                    break;
                case MAKE_A_RESERVATION:
                    makeAReservation();
                    break;
                case EDIT_A_RESERVATION:
                    EditAReservation();
                    break;
                case CANCEL_A_RESERVATION:
                    cancelAReservation();
                    break;
            }
        } while (option != MainMenuOption.EXIT);
    }

    private void viewReservationsForHostWithPrompt() {
        view.displayHeader("View Reservations for Host");
        Host host = view.getHostByEmailSearch(hostService.getAll());
        viewReservationsForHost(host);
        view.enterToContinue();
    }

    private void viewReservationsForHost(Host host) {
        if (host == null) {
            view.displayStatus(false,"Host was not found.");
        } else {
            List<Reservation> reservations = reservationService.getByHostId(host.getId());
            List<Guest> guests = guestService.getAll();
            view.displayReservations(reservations, guests);
        }
    }

    private void makeAReservation() throws DataException {
        view.displayHeader("Make a Reservation");

        Guest guest = view.getGuestByEmailSearch(guestService.getAll());
        if (guest == null) {
            view.enterToContinue();
            return;
        }
        Host host = view.getHostByEmailSearch(hostService.getAll());
        if (host == null) {
            view.enterToContinue();
            return;
        }
        viewReservationsForHost(host);
        LocalDate startDate = view.getDate("Select a start date [MM/dd/yyyy]: ");
        LocalDate endDate = view.getDate("Select an end date [MM/dd/yyyy]: ");
        Reservation reservation = new Reservation(host.getId(),startDate,endDate, guest.getId());
        reservation.setTotal(reservationService.recalculateReservationTotal(reservation));
        view.displayReservation(reservation,guest);
        if (view.confirm("Would you like to make this reservation? [y/n]: ")) {
            Result<Reservation> result = reservationService.add(reservation);
            view.displayStatus(result.isSuccess(), result.getErrorMessages());
        } else {
            view.displayMessage("Reservation was not added.");
        }
        view.enterToContinue();
    }

    private void EditAReservation() throws DataException {
        view.displayHeader("Edit a Reservation");
        Host host = view.getHostByEmailSearch(hostService.getAll());
        if (host == null) {
            view.enterToContinue();
            return;
        }
        List<Reservation> reservations = reservationService.getByHostId(host.getId());
        List<Guest> guests = guestService.getAll();
        Reservation reservation = view.getReservation(reservations, guests);
        if (reservation == null) {
            view.displayMessage("Reservation was not found.");
            view.enterToContinue();
            return;
        }
        reservation.setStartDate(view.getDate("Select a start date [MM/dd/yyyy]: "));
        reservation.setEndDate(view.getDate("Select an end date [MM/dd/yyyy]: "));
        reservation.setTotal(reservationService.recalculateReservationTotal(reservation));
        view.displayReservation(reservation,guestService.getById(reservation.getGuestId()));
        if (view.confirm("Would you like to update this reservation? [y/n]: ")) {
            Result<Reservation> result = reservationService.update(reservation);
            view.displayStatus(result.isSuccess(), result.getErrorMessages());
        } else {
            view.displayMessage("Reservation was not changed.");
        }
        view.enterToContinue();
    }

    private void cancelAReservation() throws DataException {
        view.displayHeader("Cancel a Reservation");
        Host host = view.getHostByEmailSearch(hostService.getAll());
        if (host == null) {
            view.enterToContinue();
            return;
        }
        List<Reservation> reservations = reservationService.getByHostId(host.getId()).stream()
                .filter(reservation -> reservation.getStartDate().isAfter(LocalDate.now()))
                .collect(Collectors.toList());
        if (reservations.isEmpty()) {
            view.displayMessage("No reservations found.");
            view.enterToContinue();
            return;
        }
        List<Guest> guests = guestService.getAll();
        Reservation reservation = view.getReservation(reservations, guests);
        if (reservation == null) {
            view.displayMessage("Reservation was not found.");
            view.enterToContinue();
            return;
        }
        view.displayReservation(reservation,guestService.getById(reservation.getGuestId()));
        if (view.confirm("Would you like to cancel this reservation? [y/n]: ")) {
            Result<Reservation> result = reservationService.delete(reservation.getHostId(), reservation.getId());
            view.displayStatus(result.isSuccess(), result.getErrorMessages());
        } else {
            view.displayMessage("Reservation was not changed.");
        }
        view.enterToContinue();
    }
}
