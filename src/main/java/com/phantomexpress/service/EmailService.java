package com.phantomexpress.service;

import com.phantomexpress.model.Booking;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;

@Service
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${phantom.mail.simulation:true}")
    private boolean simulation;

    @Value("${phantom.mail.from:phantom-express@shadowrails.co.uk}")
    private String fromAddress;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendBookingConfirmation(Booking booking) {
        String subject = "The Phantom Express - Booking Confirmation #" + booking.getConfirmationCode();
        String body = buildBookingEmail(booking);
        dispatch(booking.getCustomerEmail(), subject, body);
    }

    public void sendDelayNotification(Booking booking, int delayMinutes, String trainName) {
        String subject = "The Phantom Express - Delay Notice: " + trainName;
        String body = buildDelayEmail(booking, delayMinutes, trainName);
        dispatch(booking.getCustomerEmail(), subject, body);
    }

    private void dispatch(String to, String subject, String body) {
        if (simulation) {
            log.info("\n" + "═".repeat(65));
            log.info("  PHANTOM TELEGRAPH  (simulated email)");
            log.info("  To      : {}", to);
            log.info("  Subject : {}", subject);
            log.info("─".repeat(65));
            log.info("\n{}", body);
            log.info("═".repeat(65) + "\n");
            return;
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromAddress);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(body, false);
            mailSender.send(message);
            log.info("Email sent to {}", to);
        } catch (Exception e) {
            log.error("Failed to dispatch telegram to {}: {}", to, e.getMessage());
        }
    }

    private String buildBookingEmail(Booking booking) {
        return """
                ╔══════════════════════════════════════════════════════╗
                ║         THE PHANTOM EXPRESS RAILWAY COMPANY         ║
                ║              ~ Tickets to the Unknown ~              ║
                ╚══════════════════════════════════════════════════════╝

                Dear Passenger %s,

                Your journey through the shadows has been confirmed.
                The locomotive awaits you at the appointed hour.

                ┌──────────────────────────────────────────────────────┐
                │  BOOKING DETAILS                                     │
                ├──────────────────────────────────────────────────────┤
                │  Confirmation Code : %-32s│
                │  Train             : %-32s│
                │  From              : %-32s│
                │  To                : %-32s│
                │  Date              : %-32s│
                │  Seats Reserved    : %-32s│
                └──────────────────────────────────────────────────────┘

                Keep this telegram. The conductor shall ask for it.
                May your journey be swift and your arrival... expected.

                — The Phantom Express Railway Authority
                  "We carry you through the dark so you need not walk it."
                """.formatted(
                booking.getCustomerName(),
                booking.getConfirmationCode(),
                booking.getSchedule().getRoute().getTrain().getName(),
                booking.getFromStation(),
                booking.getToStation(),
                booking.getSchedule().getDate().toString(),
                booking.getSeats()
        );
    }

    private String buildDelayEmail(Booking booking, int delayMinutes, String trainName) {
        return """
                ╔══════════════════════════════════════════════════════╗
                ║         THE PHANTOM EXPRESS RAILWAY COMPANY         ║
                ║               ~ Delay Notification ~                ║
                ╚══════════════════════════════════════════════════════╝

                Dear Passenger %s,

                The shadows have conspired against us this day.
                We regret to inform you of the following disturbance:

                ┌──────────────────────────────────────────────────────┐
                │  DELAY INFORMATION                                   │
                ├──────────────────────────────────────────────────────┤
                │  Train             : %-32s│
                │  Booking Code      : %-32s│
                │  Delay             : %-28s min│
                └──────────────────────────────────────────────────────┘

                We extend our sincerest apologies for this disruption
                to your passage through the gothic provinces.

                The Phantom Express shall arrive, though perhaps not
                precisely as the schedule foretold.

                — The Phantom Express Railway Authority
                  "Even phantoms are sometimes delayed by the mist."
                """.formatted(
                booking.getCustomerName(),
                trainName,
                booking.getConfirmationCode(),
                delayMinutes
        );
    }
}
