package service;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import model.Booking;
import java.io.FileOutputStream;

public class PdfService {

    public static void generateTicket(Booking booking, String filePath) throws Exception {
        Document document = new Document();
        PdfWriter.getInstance(document, new FileOutputStream(filePath));
        document.open();

        // Title
        Font titleFont = new Font(Font.FontFamily.HELVETICA, 20, Font.BOLD);
        Paragraph title = new Paragraph("RAILWAY TICKET", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(20);
        document.add(title);

        // Booking ID
        Font boldFont = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD);
        Font normalFont = new Font(Font.FontFamily.HELVETICA, 12);

        Paragraph bookingId = new Paragraph();
        bookingId.add(new Chunk("Booking ID: ", boldFont));
        bookingId.add(new Chunk(booking.getBookingId(), normalFont));
        bookingId.setSpacingAfter(10);
        document.add(bookingId);

        // Passenger Name
        Paragraph passengerName = new Paragraph();
        passengerName.add(new Chunk("Passenger Name: ", boldFont));
        passengerName.add(new Chunk(booking.getUserName(), normalFont));
        passengerName.setSpacingAfter(10);
        document.add(passengerName);

        // Train Name
        Paragraph trainName = new Paragraph();
        trainName.add(new Chunk("Train Name: ", boldFont));
        trainName.add(new Chunk(booking.getTrainName(), normalFont));
        trainName.setSpacingAfter(10);
        document.add(trainName);

        // Route
        Paragraph route = new Paragraph();
        route.add(new Chunk("From: ", boldFont));
        route.add(new Chunk(booking.getFrom() + "  →  ", normalFont));
        route.add(new Chunk("To: ", boldFont));
        route.add(new Chunk(booking.getTo(), normalFont));
        route.setSpacingAfter(10);
        document.add(route);

        // Date and Time
        Paragraph dateTime = new Paragraph();
        dateTime.add(new Chunk("Date: ", boldFont));
        dateTime.add(new Chunk(booking.getDate(), normalFont));
        dateTime.add(new Chunk("    Departure Time: ", boldFont));
        dateTime.add(new Chunk(booking.getDepartureTime(), normalFont));
        dateTime.setSpacingAfter(10);
        document.add(dateTime);

        // Class
        Paragraph seatClass = new Paragraph();
        seatClass.add(new Chunk("Class: ", boldFont));
        seatClass.add(new Chunk(booking.getSeatClass(), normalFont));
        seatClass.setSpacingAfter(10);
        document.add(seatClass);

        // Seats
        Paragraph seats = new Paragraph();
        seats.add(new Chunk("Seat Numbers: ", boldFont));
        seats.add(new Chunk(String.join(", ", booking.getSeats()), normalFont));
        seats.setSpacingAfter(10);
        document.add(seats);

        // Total Price
        Paragraph price = new Paragraph();
        price.add(new Chunk("Total Price: ", boldFont));
        price.add(new Chunk("৳" + booking.getTotalPrice(), normalFont));
        price.setSpacingAfter(20);
        document.add(price);

        // Footer
        Paragraph footer = new Paragraph("Thank you for traveling with us!", normalFont);
        footer.setAlignment(Element.ALIGN_CENTER);
        document.add(footer);

        document.close();
    }
}