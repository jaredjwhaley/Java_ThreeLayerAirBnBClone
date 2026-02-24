package learn.mastery.ui;

import learn.mastery.models.Guest;
import learn.mastery.models.Host;
import learn.mastery.models.Reservation;
import org.springframework.stereotype.Component;

import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class View {

    private final ConsoleIO io;

    public View(ConsoleIO io) {
        this.io = io;
    }

    public MainMenuOption selectMainMenuOption() {
        displayHeader("Main Menu");
        int min = Integer.MAX_VALUE;
        int max = Integer.MIN_VALUE;
        for (MainMenuOption option : MainMenuOption.values()) {
            if (!option.isHidden()) {
                io.printf("%s. %s%n", option.getValue(), option.getMessage());
            }
            min = Math.min(min, option.getValue());
            max = Math.max(max, option.getValue());
        }

        String message = String.format("Select [%s-%s]: ", min, max);
        return MainMenuOption.fromValue(io.readInt(message, min, max));
    }

    public LocalDate getDate(String prompt) {
        return io.readLocalDate(prompt);
    }

    public String getState() {
        return io.readRequiredString("Select a State [i.e. AL]: ");
    }

    public void enterToContinue() {
        io.readString("Press [Enter] to continue.");
    }

    // display only
    public void displayHeader(String message) {
        io.println("");
        io.println(message);
        io.println("=".repeat(message.length()));
    }

    public void displayException(Exception ex) {
        displayHeader("A critical error occurred:");
        io.println(ex.getMessage());
    }

    public void displayStatus(boolean success, String message) {
        displayStatus(success, List.of(message));
    }

    public void displayStatus(boolean success, List<String> messages) {
        displayHeader(success ? "Success" : "Error");
        for (String message : messages) {
            io.println(message);
        }
    }

    public String getEmail(String prompt) {
        return io.readRequiredString(prompt);
    }

    public void displayReservations(List<Reservation> reservations, List<Guest> guests) {
        if (reservations.isEmpty()) {
            io.println("There are no reservations for that host.");
            return;
        }
        List<Reservation> sortedReservations = reservations.stream()
                .sorted(Comparator.comparing(Reservation::getStartDate))
                .collect(Collectors.toList());
        for (Reservation reservation : sortedReservations) {
            Guest guest = guests.stream()
                    .filter(g -> g.getId() == reservation.getGuestId())
                    .findFirst()
                    .orElse(null);
            assert guest != null;
            io.printf("ID: %s, %s - %s, Guest: %s %s, Email: %s%n", reservation.getId(),
                    reservation.getStartDate(), reservation.getEndDate(), guest.getFirstName(),
                    guest.getLastName(), guest.getEmail());
        }
    }

    public void displayReservation(Reservation reservation, Guest guest) {
        io.printf("%nDates: %s, %s - %s, Guest: %s %s, Email: %s, Cost: $%s%n",
                reservation.getStartDate(), reservation.getEndDate(), guest.getFirstName(), guest.getLastName(),
                guest.getEmail(), reservation.getTotal().setScale(2, RoundingMode.HALF_EVEN));
    }

    public boolean confirm(String prompt) {
        return io.readBoolean(prompt);
    }

    public void displayMessage(String message) {
        io.println(message);
    }

    public Reservation getReservation(List<Reservation> reservations, List<Guest> guests) {
        displayReservations(reservations, guests);
        int reservationId = io.readInt("Please select a reservation by its ID number: ");
        return reservations.stream()
                .filter(reservation -> reservation.getId() == reservationId)
                .findFirst().orElse(null);
    }

    public Host getHostByEmailSearch(List<Host> hosts) {
        String emailPart = io.readRequiredString("Please enter all or part of the host's email: ");
        List<Host> matchedHosts= hosts.stream()
                .filter(h -> h.getEmail().toLowerCase().contains(emailPart.trim().toLowerCase()))
                .sorted(Comparator.comparing(Host::getState).reversed()
                        .thenComparing(Host::getCity).reversed()
                        .thenComparing(Host::getPostalCode)
                        .thenComparing(Host::getStandardRate)
                        .thenComparing(Host::getWeekendRate)
                        .thenComparing(Host::getEmail).reversed())
                .collect(Collectors.toList());
        if (matchedHosts.isEmpty()) {
            io.println("No hosts found for that input.");
            return null;
        }
        int selection = -1;
        int recordsPerView = 10;
        int viewNumber = 0;
        do {
            for (int i = (viewNumber*recordsPerView); i < Math.min(matchedHosts.size(), recordsPerView*(viewNumber+1)); i++) {
                io.printf("%4s: %s%n      %s%n      %s, %s %s%n      %s%n      %s%n      Standard Rate: %s%n      Weekend Rate: %s%n",
                        i+1, matchedHosts.get(i).getLastName(),
                        matchedHosts.get(i).getAddress(), matchedHosts.get(i).getCity(),
                        matchedHosts.get(i).getState(), matchedHosts.get(i).getPostalCode(),
                        matchedHosts.get(i).getPhone(), matchedHosts.get(i).getEmail(),
                        matchedHosts.get(i).getStandardRate(), matchedHosts.get(i).getWeekendRate());
            }
            selection = io.readIntOrBlank(String.format("Please select one of the entries above by their number,%nor press enter to see the next page of results [%s - %s]: ",
                    viewNumber*recordsPerView + 1, Math.min(matchedHosts.size(), recordsPerView*(viewNumber+1))),
                    viewNumber*recordsPerView, Math.min(matchedHosts.size(), recordsPerView*(viewNumber+1))) - 1;
            viewNumber++;
        } while (selection <= 0 && viewNumber*recordsPerView < matchedHosts.size());
        if (selection <= -1) {
            io.println("No host selected. Please refine your search.");
            return null;
        } else {
            return matchedHosts.get(selection);
        }
    }

    public Guest getGuestByEmailSearch(List<Guest> guests) {
        String emailPart = io.readRequiredString("Please enter all or part of the guest's email: ");
        List<Guest> matchedGuests= guests.stream()
                .filter(h -> h.getEmail().toLowerCase().contains(emailPart.trim().toLowerCase()))
                .sorted(Comparator.comparing(Guest::getLastName).reversed()
                        .thenComparing(Guest::getFirstName).reversed()
                        .thenComparing(Guest::getEmail).reversed()
                        .thenComparing(Guest::getPhone)
                        .thenComparing(Guest::getPhone)
                        .thenComparing(Guest::getId))
                .collect(Collectors.toList());
        if (matchedGuests.isEmpty()) {
            io.println("No guests found for that input.");
            return null;
        }
        int selection = -1;
        int recordsPerView = 25;
        int viewNumber = 0;
        do {
            for (int i = (viewNumber*recordsPerView); i < Math.min(matchedGuests.size(), recordsPerView*(viewNumber+1)); i++) {
                io.printf("%4s: %s %s%n      %s%n      %s%n",
                        i+1, matchedGuests.get(i).getFirstName(), matchedGuests.get(i).getLastName(),
                        matchedGuests.get(i).getEmail(), matchedGuests.get(i).getPhone());
            }
            selection = io.readIntOrBlank(String.format("Please select one of the entries above by their number,%nor press enter to see the next page of results [%s - %s]: ",
                            viewNumber*recordsPerView + 1, Math.min(matchedGuests.size(), recordsPerView*(viewNumber+1))),
                    viewNumber*recordsPerView, Math.min(matchedGuests.size(), recordsPerView*(viewNumber+1))) - 1;
            viewNumber++;
        } while (selection <= 0 && viewNumber*recordsPerView < matchedGuests.size());
        if (selection <= -1) {
            io.println("No guest selected. Please refine your search.");
            return null;
        } else {
            return matchedGuests.get(selection);
        }
    }
}
