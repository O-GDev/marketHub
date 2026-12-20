package africa.estore.markethub.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class SmtpMailService implements MailService {
    private final JavaMailSender mailSender;

    @Value("${app.mail.from:no-reply@markethub.local}")
    private String from;
    @Value("${app.mail.enabled:false}")
    private boolean enabled;
    @Value("${app.public-base-url:}")
    private String publicBaseUrl;
    @Value("${app.mail.verify-path:/verify-email?token=}")
    private String verifyPath;
    @Value("${app.mail.reset-path:/reset-password?token=}")
    private String resetPath;

    @Override
    public void sendVerificationEmail(String to, String token) {
        send(to, "Verify your MarketHub email", "Verify your email", buildLink(verifyPath, token), token);
    }

    @Override
    public void sendPasswordResetEmail(String to, String token) {
        send(to, "Reset your MarketHub password", "Reset your password", buildLink(resetPath, token), token);
    }

    private void send(String to, String subject, String action, String link, String token) {
        if (!enabled) {
            log.info("Mail disabled. {} for {} token={}", subject, to, token);
            return;
        }
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, "UTF-8");
            helper.setFrom(from);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(buildBody(action, link, token), true);
            mailSender.send(message);
        } catch (MailException | MessagingException e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage());
            throw new IllegalStateException("Unable to send email", e);
        }
    }

    private String buildLink(String path, String token) {
        if (publicBaseUrl == null || publicBaseUrl.isBlank()) return null;
        String base = publicBaseUrl.endsWith("/") ? publicBaseUrl.substring(0, publicBaseUrl.length() - 1) : publicBaseUrl;
        String p = path.startsWith("/") ? path : "/" + path;
        return base + p + token;
    }

    private String buildBody(String action, String link, String token) {
        StringBuilder sb = new StringBuilder();
        sb.append("<p>").append(action).append("</p>");
        if (link != null) {
            sb.append("<p><a href=\"").append(link).append("\">").append(action).append("</a></p>");
        }
        sb.append("<p>Code: <strong>").append(token).append("</strong></p>");
        sb.append("<p>If you did not request this, ignore this email.</p>");
        return sb.toString();
    }
}
