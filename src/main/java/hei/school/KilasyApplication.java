package hei.school;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class KilasyApplication {

    @Bean
    public SubmissionController.SmsNotifier smsNotifier(
            @Value("${kilasy.sms.simulate-failure:false}") boolean simulateFailure) {
        return (phone, exerciseTitle, grade) -> {
            if (simulateFailure) {
                throw new IllegalStateException("Fournisseur SMS indisponible");
            }
            System.out.println("[SMS] " + phone + " : Votre note pour « " + exerciseTitle
                    + " » est disponible : " + grade.toPlainString().replace('.', ',') + "/20.");
        };
    }

    public static void main(String[] args) {
        SpringApplication.run(KilasyApplication.class, args);
    }
}
