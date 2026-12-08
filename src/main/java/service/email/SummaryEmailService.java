package service.email;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import model.dto.DailySummaryReport;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import repository.userRepo.UserRepository;

import java.math.BigDecimal;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class SummaryEmailService {
    private final JavaMailSender mailSender;
    private final UserRepository userRepository;

    public void sendDailySummary(String email,DailySummaryReport report){
        try{
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message,"UTF-8");

            helper.setFrom("noreply@budgetbud.app");
            helper.setTo(email);
            helper.setSubject("Your BudgetBud Summary for "+ report.summaryDate());
            helper.setText(buildHtmlBody(report),true);

            mailSender.send(message);
        }catch(MessagingException e){
            throw new RuntimeException("Failed to build email for email= "+email,e);
        }
    }

    private String buildHtmlBody(DailySummaryReport reports){
        StringBuilder rows = new StringBuilder();
        BigDecimal totalSpent = BigDecimal.ZERO;
        for(Map.Entry<String, BigDecimal[]>report:reports.budgetSummary().entrySet()){
            String budgetName= report.getKey();
            BigDecimal[] values = report.getValue();
            totalSpent = totalSpent.add(values[0]);
            rows.append("""
                    <tr>
                        <td>%s</td>
                        <td>%s</td>
                        <td>%s</td>
                    </tr>""".formatted(budgetName,values[0],values[1]));
        }

        return """
        <h2>Daily Budget Summary (%s)</h2>
        <p>Total Spent Yesterday: <strong>%s</strong></p>
        <table border="1" cellpadding="6" cellspacing="0">
          <thead>
            <tr>
              <th>Budget</th>
              <th>Spent</th>
              <th>Remaining</th>
            </tr>
          </thead>
          <tbody>
            %s
          </tbody>
        </table>
        """.formatted(
                reports.summaryDate(),
                totalSpent,
                rows.toString()
        );
    }
}
