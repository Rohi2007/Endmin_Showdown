import javax.mail.*;
import javax.mail.internet.*;
import java.util.Properties;
import java.io.UnsupportedEncodingException;

public class EmailService {

    private static final String SENDER_EMAIL =
            System.getenv("ENDMIN_EMAIL");

    private static final String APP_PASSWORD =
            System.getenv("ENDMIN_EMAIL_PASSWORD");

    private static final String SMTP_HOST = "smtp.gmail.com";
    private static final String SMTP_PORT = "587";

    // Check whether email credentials are configured
    public static boolean isConfigured() {

        return SENDER_EMAIL != null
                && !SENDER_EMAIL.isBlank()
                && APP_PASSWORD != null
                && !APP_PASSWORD.isBlank();
    }

    // Create a secure SMTP session
    private static Session createMailSession() {

        Properties props = new Properties();

        props.put("mail.smtp.host", SMTP_HOST);
        props.put("mail.smtp.port", SMTP_PORT);
        props.put("mail.smtp.auth", "true");

        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.starttls.required", "true");
        props.put("mail.smtp.ssl.checkserveridentity", "true");

        props.put("mail.smtp.connectiontimeout", "5000");
        props.put("mail.smtp.timeout", "5000");
        props.put("mail.smtp.writetimeout", "5000");

        return Session.getInstance(props, new Authenticator() {

            @Override
            protected PasswordAuthentication getPasswordAuthentication() {

                return new PasswordAuthentication(
                        SENDER_EMAIL,
                        APP_PASSWORD
                );
            }
        });
    }

    // Common email sending method
    private static boolean sendEmail(
            String recipientEmail,
            String subject,
            String emailBody) {

        // Disable email when credentials are unavailable
        if (!isConfigured()) {
            System.err.println("Email service is not configured.");
            return false;
        }

        if (recipientEmail == null || recipientEmail.isBlank()) {
            System.err.println("Invalid recipient email.");
            return false;
        }

        try {

            Session session = createMailSession();

            MimeMessage message = new MimeMessage(session);

            try {
                message.setFrom(
                        new InternetAddress(
                                SENDER_EMAIL,
                                "Endmin Showdown"
                        )
                );
            } catch (UnsupportedEncodingException e) {
                message.setFrom(new InternetAddress(SENDER_EMAIL));
            }

            InternetAddress recipient =
                    new InternetAddress(recipientEmail, true);

            recipient.validate();

            message.setRecipient(
                    Message.RecipientType.TO,
                    recipient
            );

            message.setSubject(subject, "UTF-8");
            message.setText(emailBody, "UTF-8");

            Transport.send(message);

            System.out.println("Email sent successfully.");

            return true;

        } catch (Exception e) {

            System.err.println(
                    "Email delivery failed: "
                    + e.getClass().getSimpleName()
            );

            return false;
        }
    }

    // Send password reset verification code
    public static boolean sendVerificationCode(
            String recipientEmail,
            String code) {

        if (code == null || code.isBlank()) {
            return false;
        }

        String subject =
                "Password Reset Verification Code - Endmin Showdown";

        String emailBody =
                "Hello,\n\n"
                + "You requested to reset your password "
                + "for Endmin Showdown.\n\n"
                + "Your verification code is: " + code + "\n\n"
                + "This code will expire in 10 minutes.\n"
                + "If you didn't request this, "
                + "please ignore this email.\n\n"
                + "Best regards,\n"
                + "Endmin Showdown Team";

        return sendEmail(
                recipientEmail,
                subject,
                emailBody
        );
    }

    // Send welcome email after registration
    public static boolean sendWelcomeEmail(
            String recipientEmail,
            String username) {

        String subject = "Welcome to Endmin Showdown!";

        String emailBody =
                "Hello " + username + ",\n\n"
                + "Welcome to Endmin Showdown!\n\n"
                + "Your account has been successfully created.\n"
                + "You can now login with your username "
                + "and password.\n\n"
                + "Master Your Games!\n\n"
                + "Best regards,\n"
                + "Endmin Showdown Team";

        return sendEmail(
                recipientEmail,
                subject,
                emailBody
        );
    }
}