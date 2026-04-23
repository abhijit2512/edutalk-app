package com.flc.booking;

import com.flc.booking.enums.LessonType;
import com.flc.booking.exception.BookingException;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        LeisureCentre centre = new LeisureCentre("Furzefield Leisure Centre");
        seed(centre);

        try (Scanner in = new Scanner(System.in)) {
            while (true) {
                printMenu(centre.getName());
                String choice = in.nextLine().trim();
                try {
                    switch (choice) {
                        case "1": listMembers(centre); break;
                        case "2": registerMember(centre, in); break;
                        case "3": viewTimetableByDay(centre, in); break;
                        case "4": viewTimetableByType(centre, in); break;
                        case "5": bookLesson(centre, in); break;
                        case "6": changeBooking(centre, in); break;
                        case "7": cancelBooking(centre, in); break;
                        case "8": addReview(centre, in); break;
                        case "9": System.out.println(centre.attendanceReport(8).render()); break;
                        case "10": System.out.println(centre.incomeReport().render()); break;
                        case "0": System.out.println("Goodbye."); return;
                        default: System.out.println("Unknown option: " + choice);
                    }
                } catch (BookingException e) {
                    System.out.println("Error: " + e.getMessage());
                } catch (RuntimeException e) {
                    System.out.println("Invalid input: " + e.getMessage());
                }
            }
        }
    }

    private static void printMenu(String name) {
        System.out.println();
        System.out.println("--- " + name + " ---");
        System.out.println(" 1) List members");
        System.out.println(" 2) Register new member");
        System.out.println(" 3) View timetable by day");
        System.out.println(" 4) View timetable by exercise type");
        System.out.println(" 5) Book a lesson");
        System.out.println(" 6) Change a booking");
        System.out.println(" 7) Cancel a booking");
        System.out.println(" 8) Leave a review");
        System.out.println(" 9) Attendance & rating report (first 8 days)");
        System.out.println("10) Income report");
        System.out.println(" 0) Exit");
        System.out.print("Choice: ");
    }

    private static void seed(LeisureCentre centre) {
        LocalDate start = LocalDate.of(2025, 1, 4); // Saturday
        List<LessonType> cycle = Arrays.asList(
            LessonType.YOGA, LessonType.ZUMBA, LessonType.AQUACISE,
            LessonType.BOX_FIT, LessonType.BODY_BLITZ);
        centre.getTimetable().generate(start, 8, cycle);

        centre.registerMember("Alice Smith", "alice@example.com");
        centre.registerMember("Bob Jones", "bob@example.com");
        centre.registerMember("Carol Davies", "carol@example.com");
        centre.registerMember("David Evans", "david@example.com");
    }

    private static void listMembers(LeisureCentre centre) {
        for (Member m : centre.getMembers()) {
            System.out.printf("  #%d %s <%s>%n", m.getId(), m.getName(), m.getEmail());
        }
    }

    private static void registerMember(LeisureCentre centre, Scanner in) {
        System.out.print("Name: ");
        String name = in.nextLine();
        System.out.print("Email: ");
        String email = in.nextLine();
        Member m = centre.registerMember(name, email);
        System.out.println("Registered: " + m);
    }

    private static void viewTimetableByDay(LeisureCentre centre, Scanner in) {
        System.out.print("Date (YYYY-MM-DD): ");
        LocalDate d = LocalDate.parse(in.nextLine().trim());
        List<Lesson> lessons = centre.viewTimetableByDay(d);
        if (lessons.isEmpty()) {
            System.out.println("No lessons on " + d);
            return;
        }
        for (Lesson l : lessons) {
            System.out.printf("  #%d %-10s %-10s  seats: %d/%d  £%.2f%n",
                l.getId(), l.getType().getDisplayName(),
                l.getTimeSlot().getDisplayName(),
                l.getActiveBookingCount(), Lesson.MAX_CAPACITY,
                l.getPrice());
        }
    }

    private static void viewTimetableByType(LeisureCentre centre, Scanner in) {
        System.out.print("Exercise (Yoga/Zumba/Aquacise/Box Fit/Body Blitz): ");
        LessonType t = LessonType.fromDisplayName(in.nextLine().trim());
        for (Lesson l : centre.viewTimetableByType(t)) {
            System.out.printf("  #%d %s %s  seats: %d/%d%n",
                l.getId(), l.getDate(), l.getTimeSlot().getDisplayName(),
                l.getActiveBookingCount(), Lesson.MAX_CAPACITY);
        }
    }

    private static void bookLesson(LeisureCentre centre, Scanner in) {
        System.out.print("Member id: ");
        int mid = Integer.parseInt(in.nextLine().trim());
        System.out.print("Lesson id: ");
        int lid = Integer.parseInt(in.nextLine().trim());
        Booking b = centre.book(mid, lid);
        System.out.println("Booked: " + b);
    }

    private static void changeBooking(LeisureCentre centre, Scanner in) {
        System.out.print("Booking id: ");
        int bid = Integer.parseInt(in.nextLine().trim());
        System.out.print("New lesson id: ");
        int lid = Integer.parseInt(in.nextLine().trim());
        Booking b = centre.changeBooking(bid, lid);
        System.out.println("New booking: " + b);
    }

    private static void cancelBooking(LeisureCentre centre, Scanner in) {
        System.out.print("Booking id: ");
        int bid = Integer.parseInt(in.nextLine().trim());
        centre.cancelBooking(bid);
        System.out.println("Cancelled booking " + bid);
    }

    private static void addReview(LeisureCentre centre, Scanner in) {
        System.out.print("Member id: ");
        int mid = Integer.parseInt(in.nextLine().trim());
        System.out.print("Lesson id: ");
        int lid = Integer.parseInt(in.nextLine().trim());
        System.out.print("Rating (1-5): ");
        int r = Integer.parseInt(in.nextLine().trim());
        System.out.print("Comment: ");
        String c = in.nextLine();
        Review rv = centre.addReview(mid, lid, r, c);
        System.out.println("Review added: " + rv);
    }
}
