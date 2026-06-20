package com.exemplo.emailservice.service;

import com.exemplo.emailservice.dto.EmailRecordDto;
import com.exemplo.emailservice.entity.EmailModel;
import com.exemplo.emailservice.enums.StatusEmail;
import com.exemplo.emailservice.repository.EmailRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class EmailService {

    @Autowired
    private EmailRepository emailRepository;

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String emailFrom;

    public EmailModel sendEmail(EmailRecordDto emailRecordDto) {
        EmailModel emailModel = new EmailModel();
        emailModel.setUserId(emailRecordDto.userId());
        emailModel.setEmailFrom(emailFrom);
        emailModel.setEmailTo(emailRecordDto.emailTo());
        emailModel.setSubject(emailRecordDto.subject());
        emailModel.setText(emailRecordDto.text());
        emailModel.setSendDateEmail(LocalDateTime.now());

        try {
            SimpleMailMessage mailMessage = new SimpleMailMessage();
            mailMessage.setFrom(emailFrom);
            mailMessage.setTo(emailRecordDto.emailTo());
            mailMessage.setSubject(emailRecordDto.subject());
            mailMessage.setText(emailRecordDto.text());

            mailSender.send(mailMessage);
            emailModel.setStatusEmail(StatusEmail.SENT);
        } catch (Exception e) {
            emailModel.setStatusEmail(StatusEmail.ERROR);
            System.err.println("Erro ao enviar email: " + e.getMessage());
        }

        return emailRepository.save(emailModel);
    }
}
