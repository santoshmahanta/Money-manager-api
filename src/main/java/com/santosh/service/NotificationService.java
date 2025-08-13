package com.santosh.service;

import com.santosh.dto.ExpenseDTO;
import com.santosh.entity.ProfileEntity;
import com.santosh.repository.ProfileRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class NotificationService {

    private final ProfileRepository profileRepository;
    private final EmailService emailService;
    private final ExpenseService expenseService;
    private final IncomeService incomeService;

    @Value("${money.manager.frontend.url}")
    private String frontendUrl;

    public NotificationService(ProfileRepository profileRepository,
                               EmailService emailService,
                               ExpenseService expenseService,
                               IncomeService incomeService) {
        this.profileRepository = profileRepository;
        this.emailService = emailService;
        this.expenseService = expenseService;
        this.incomeService = incomeService;
    }

    // Every day at 10:00 PM IST
    @Scheduled(cron = "0 0 22 * * *", zone = "Asia/Kolkata")
    public void sendDailyReminder() {
        List<ProfileEntity> profiles = profileRepository.findAll();

        for (ProfileEntity profile : profiles) {
            BigDecimal totalIncome = incomeService.getTotalIncomeForCurrentUser(profile.getId());
            BigDecimal totalExpense = expenseService.getTotalExpenseForCurrentUser(profile.getId());

            if (totalIncome == null) totalIncome = BigDecimal.ZERO;
            if (totalExpense == null) totalExpense = BigDecimal.ZERO;

            String subject = "Your Daily Money Summary 💰";
            String message =
                    "Hello " + profile.getName() + ",\n\n" +
                            "Here's your summary for today:\n" +
                            "- Total Income: ₹" + totalIncome + "\n" +
                            "- Total Expenses: ₹" + totalExpense + "\n" +
                            "- Balance: ₹" + totalIncome.subtract(totalExpense) + "\n\n" +
                            "View details here: " + frontendUrl + "/dashboard\n\n" +
                            "Have a great day! 😊";

            emailService.sendEmail(profile.getEmail(), subject, message);
            System.out.println("Daily reminder sent to " + profile.getEmail());
        }
    }

    // Sends last 5 expenses to the user’s email
    public void sendRecentActivityEmail(Long profileId) {
        ProfileEntity profile = getProfileOrThrow(profileId);

        List<ExpenseDTO> latest = expenseService.getLatest5ExpensesForCurrentUser();
        String subject = "Your recent spending activity";
        String body = buildRecentActivityHtml(profile, latest);

        emailService.sendHtml(profile.getEmail(), subject, body);
    }

    // Sends a current month summary
    public void sendCurrentMonthSummaryEmail(Long profileId) {
        ProfileEntity profile = getProfileOrThrow(profileId);

        LocalDate now = LocalDate.now();
        List<ExpenseDTO> monthExpenses = expenseService.getCurrentMonthExpensesForCurrentUser();
        BigDecimal total = monthExpenses.stream()
                .map(ExpenseDTO::getAmount)
                .filter(a -> a != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        String subject = "Monthly summary: " + now.getMonth() + " " + now.getYear();
        String body = buildMonthlySummaryHtml(profile, monthExpenses.size(), total);

        emailService.sendHtml(profile.getEmail(), subject, body);
    }

    // Sends overspending alert
    public void checkAndNotifyOverspend(Long profileId, BigDecimal threshold) {
        ProfileEntity profile = getProfileOrThrow(profileId);
        BigDecimal total = expenseService.getTotalExpenseForCurrentUser(profileId);

        if (total != null && threshold != null && total.compareTo(threshold) > 0) {
            String subject = "Alert: You’ve crossed your spending threshold";
            String body = buildOverspendHtml(profile, total, threshold);
            emailService.sendHtml(profile.getEmail(), subject, body);
        }
    }

    // ===== Helpers =====
    private ProfileEntity getProfileOrThrow(Long profileId) {
        Optional<ProfileEntity> opt = profileRepository.findById(profileId);
        if (opt.isEmpty()) {
            throw new IllegalArgumentException("Profile not found: " + profileId);
        }
        return opt.get();
    }

    private String buildRecentActivityHtml(ProfileEntity profile, List<ExpenseDTO> latest) {
        StringBuilder sb = new StringBuilder();
        sb.append("<h2>Hi ").append(safe(profile.getName())).append(",</h2>");
        sb.append("<p>Here are your latest expenses:</p>");
        sb.append("<ul>");
        for (ExpenseDTO e : latest) {
            sb.append("<li>")
                    .append(safe(e.getDate() != null ? e.getDate().toString() : "—"))
                    .append(" · ")
                    .append(safe(e.getName()))
                    .append(" · ₹")
                    .append(e.getAmount() != null ? e.getAmount().toPlainString() : "0")
                    .append(e.getCategoryName() != null ? " (" + safe(e.getCategoryName()) + ")" : "")
                    .append("</li>");
        }
        sb.append("</ul>");
        sb.append("<p><a href='").append(safe(frontendUrl)).append("'>Open Money Manager</a></p>");
        return wrapEmail(sb.toString());
    }

    private String buildMonthlySummaryHtml(ProfileEntity profile, int count, BigDecimal total) {
        StringBuilder sb = new StringBuilder();
        sb.append("<h2>Hi ").append(safe(profile.getName())).append(",</h2>");
        sb.append("<p>This month you recorded <strong>").append(count).append("</strong> expenses</p>");
        sb.append("<p>Total spent: <strong>₹")
                .append(total != null ? total.toPlainString() : "0")
                .append("</strong></p>");
        sb.append("<p><a href='").append(safe(frontendUrl)).append("'>Review your dashboard</a></p>");
        return wrapEmail(sb.toString());
    }

    private String buildOverspendHtml(ProfileEntity profile, BigDecimal total, BigDecimal threshold) {
        StringBuilder sb = new StringBuilder();
        sb.append("<h2>Heads up, ").append(safe(profile.getName())).append("!</h2>");
        sb.append("<p>Your total expenses (₹").append(total.toPlainString())
                .append(") have exceeded your threshold (₹").append(threshold.toPlainString()).append(").</p>");
        sb.append("<p><a href='").append(safe(frontendUrl)).append("'>Check and adjust your budget</a></p>");
        return wrapEmail(sb.toString());
    }

    private String wrapEmail(String innerHtml) {
        return """
               <html>
                 <body style="font-family: Arial, Helvetica, sans-serif; line-height:1.6; color:#111;">
                   %s
                   <hr/>
                   <p style="font-size:12px;color:#666;">This is an automated message from Money Manager.</p>
                 </body>
               </html>
               """.formatted(innerHtml);
    }

    private String safe(String s) {
        return s == null ? "" : s.replace("<", "&lt;").replace(">", "&gt;");
    }
}
	