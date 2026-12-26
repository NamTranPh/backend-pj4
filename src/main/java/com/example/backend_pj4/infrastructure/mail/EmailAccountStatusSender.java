package com.example.backend_pj4.infrastructure.mail;

import java.time.LocalDateTime;
import java.time.Year;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.example.backend_pj4.application.port.out.AccountStatusEmailSender;
import com.example.backend_pj4.application.usecase.user.ToggleUserBanService.AccountStatusChanged;
import com.example.backend_pj4.infrastructure.config.properties.MailProperties;

import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class EmailAccountStatusSender implements AccountStatusEmailSender {

    private static final DateTimeFormatter TIME_FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final JavaMailSender mailSender;
    private final MailProperties properties;

    public EmailAccountStatusSender(JavaMailSender mailSender, MailProperties properties) {
        this.mailSender = mailSender;
        this.properties = properties;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onAccountStatusChanged(AccountStatusChanged event) {
        try {
            sendStatusChanged(event.email(), event.displayName(), event.banned());
        } catch (RuntimeException exception) {
            log.error("Could not deliver account status email", exception);
        }
    }

    @Override
    public void sendStatusChanged(String email, String displayName, boolean banned) {
        String appName = properties.getFromName() != null ? properties.getFromName() : "System";
        String supportEmail = properties.getFromAddress() != null ? properties.getFromAddress() : "support@localhost";
        String safeName = escapeHtml(displayName == null || displayName.isBlank() ? "Bạn" : displayName);
        String safeEmail = escapeHtml(email != null ? email : "");
        String safeAppName = escapeHtml(appName);
        String safeSupportEmail = escapeHtml(supportEmail);
        int year = Year.now().getValue();
        String updatedAt = LocalDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh")).format(TIME_FORMATTER);

        String subjectText = banned ? "Tài khoản của bạn đã bị khóa" : "Tài khoản của bạn đã được mở khóa";
        String subject = String.format("[%s] %s", appName, subjectText);

        // Đồng bộ bảng màu với EmailOtpSender (#185FA5 xanh chủ đạo, #d9534f cảnh báo/đỏ, #f0a500 lưu ý)
        String accentColor = banned ? "#d9534f" : "#185FA5";
        String cardBg = banned ? "#fff4f4" : "#f0f4f9";
        String cardBorder = banned ? "#f5c6c6" : "#d0dce8";
        String badgeBg = banned ? "#fde2e2" : "#dce9f7";
        String badgeText = banned ? "ĐÃ BỊ KHÓA" : "ĐANG HOẠT ĐỘNG";
        String heading = banned ? "Thông báo khóa tài khoản" : "Thông báo mở khóa tài khoản";

        String intro = banned
                ? "Xin chào <strong>" + safeName + "</strong>, tài khoản của bạn vừa bị tạm khóa bởi quản trị viên "
                        + "do phát hiện vi phạm chính sách hoặc điều khoản sử dụng của hệ thống."
                : "Xin chào <strong>" + safeName + "</strong>, tài khoản của bạn đã được quản trị viên mở khóa. "
                        + "Bạn có thể đăng nhập lại và tiếp tục sử dụng dịch vụ bình thường.";

        String noticeBg = banned ? "#fff8ec" : "#f0f6fc";
        String noticeBorder = banned ? "#f0a500" : "#185FA5";
        String noticeTextColor = banned ? "#7a5200" : "#1f4e79";
        String noticeTitle = banned ? "Lưu ý quan trọng:" : "Bước tiếp theo:";
        String noticeBody = banned
                ? "Trong thời gian bị khóa, bạn không thể đăng nhập, bình luận hoặc sử dụng các tính năng có phí/cá nhân. "
                        + "Nếu bạn cho rằng đây là nhầm lẫn, hãy liên hệ bộ phận hỗ trợ kèm địa chỉ email của bạn."
                : "Hãy đăng nhập lại để tiếp tục xem phim và sử dụng đầy đủ các tính năng yêu thích. "
                        + "Nếu gặp sự cố đăng nhập, vui lòng liên hệ hỗ trợ để được kiểm tra.";

        String ctaLabel = banned ? "Liên hệ kháng nghị / hỗ trợ" : "Liên hệ hỗ trợ";

        String body = """
                <!DOCTYPE html>
                <html lang="vi">
                <head>
                  <meta charset="UTF-8" />
                  <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
                  <title>%s</title>
                </head>
                <body style="margin:0;padding:0;background:#f4f5f7;font-family:Arial,sans-serif;">
                  <table width="100%%" cellpadding="0" cellspacing="0" style="background:#f4f5f7;padding:40px 16px;">
                    <tr>
                      <td align="center">
                        <table width="560" cellpadding="0" cellspacing="0" style="background:#ffffff;border-radius:12px;overflow:hidden;border:1px solid #e0e0e0;">
                          <!-- Header -->
                          <tr>
                            <td style="background:%s;padding:28px 40px;text-align:center;">
                              <span style="font-size:22px;font-weight:bold;color:#ffffff;letter-spacing:0.5px;">%s</span>
                            </td>
                          </tr>
                          <!-- Body -->
                          <tr>
                            <td style="padding:36px 40px;">
                              <h2 style="margin:0 0 10px;font-size:22px;font-weight:600;color:#1a1a1a;">
                                %s
                              </h2>
                              <p style="margin:0 0 24px;font-size:15px;color:#555;line-height:1.7;">
                                %s
                              </p>
                              <!-- Status Summary Box (matching OTP Box style) -->
                              <table width="100%%" cellpadding="0" cellspacing="0" style="margin-bottom:24px;">
                                <tr>
                                  <td style="background:%s;border:1px solid %s;border-radius:10px;padding:22px 24px;">
                                    <p style="margin:0 0 10px;font-size:12px;color:#888;letter-spacing:1.2px;text-transform:uppercase;text-align:center;">
                                      Trạng thái tài khoản
                                    </p>
                                    <p style="margin:0 0 16px;text-align:center;">
                                      <span style="display:inline-block;background:%s;color:%s;font-size:14px;font-weight:bold;letter-spacing:1px;padding:6px 14px;border-radius:999px;">
                                        %s
                                      </span>
                                    </p>
                                    <table width="100%%" cellpadding="0" cellspacing="0" style="border-top:1px solid rgba(0,0,0,0.08);padding-top:12px;font-size:13px;color:#555;">
                                      <tr>
                                        <td style="padding:4px 0;color:#888;">Tài khoản</td>
                                        <td style="padding:4px 0;text-align:right;font-weight:600;color:#1a1a1a;">%s</td>
                                      </tr>
                                      <tr>
                                        <td style="padding:4px 0;color:#888;">Thời điểm cập nhật</td>
                                        <td style="padding:4px 0;text-align:right;font-weight:600;color:#1a1a1a;">%s (GMT+7)</td>
                                      </tr>
                                    </table>
                                  </td>
                                </tr>
                              </table>
                              <!-- Notice Box -->
                              <table width="100%%" cellpadding="0" cellspacing="0" style="margin-bottom:24px;">
                                <tr>
                                  <td style="background:%s;border-left:3px solid %s;border-radius:4px;padding:14px 16px;">
                                    <p style="margin:0;font-size:13px;color:%s;line-height:1.6;">
                                      <strong>%s</strong> %s
                                    </p>
                                  </td>
                                </tr>
                              </table>
                              <!-- CTA -->
                              <table width="100%%" cellpadding="0" cellspacing="0" style="margin-bottom:20px;">
                                <tr>
                                  <td align="center">
                                    <a href="mailto:%s?subject=%s"
                                       style="display:inline-block;background:%s;color:#ffffff;font-size:14px;font-weight:600;text-decoration:none;padding:11px 22px;border-radius:8px;">
                                      %s
                                    </a>
                                  </td>
                                </tr>
                              </table>
                              <p style="margin:0;font-size:13px;color:#888;line-height:1.7;text-align:center;">
                                Hoặc gửi email trực tiếp tới
                                <a href="mailto:%s" style="color:#185FA5;text-decoration:none;">%s</a>.
                              </p>
                            </td>
                          </tr>
                          <!-- Footer -->
                          <tr>
                            <td style="border-top:1px solid #eeeeee;padding:20px 40px;text-align:center;">
                              <p style="margin:0 0 4px;font-size:12px;color:#aaa;">
                                © %d %s. Đây là email tự động, vui lòng không phản hồi.
                              </p>
                              <p style="margin:0;font-size:12px;color:#aaa;">
                                Nếu cần hỗ trợ, liên hệ
                                <a href="mailto:%s" style="color:#185FA5;text-decoration:none;">%s</a>
                              </p>
                            </td>
                          </tr>
                        </table>
                      </td>
                    </tr>
                  </table>
                </body>
                </html>
                """.formatted(
                heading,
                accentColor,
                safeAppName,
                heading,
                intro,
                cardBg,
                cardBorder,
                badgeBg,
                accentColor,
                badgeText,
                safeEmail,
                updatedAt,
                noticeBg,
                noticeBorder,
                noticeTextColor,
                noticeTitle,
                noticeBody,
                safeSupportEmail,
                banned ? "Kh%C3%A1ng%20ngh%E1%BB%8B%20t%C3%A0i%20kho%E1%BA%A3n" : "H%E1%BB%97%20tr%E1%BB%A3%20t%C3%A0i%20kho%E1%BA%A3n",
                accentColor,
                ctaLabel,
                safeSupportEmail,
                safeSupportEmail,
                year,
                safeAppName,
                safeSupportEmail,
                safeSupportEmail);

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(supportEmail, appName);
            helper.setTo(email);
            helper.setSubject(subject);
            helper.setText(body, true);
            mailSender.send(message);
            log.info("Account status email sent to={} banned={}", email, banned);
        } catch (Exception e) {
            log.error("Failed to send account status email to={} banned={}", email, banned, e);
            throw new RuntimeException("Failed to send account status email", e);
        }
    }

    private static String escapeHtml(String value) {
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}