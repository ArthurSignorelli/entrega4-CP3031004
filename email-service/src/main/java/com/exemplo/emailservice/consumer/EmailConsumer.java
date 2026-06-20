package com.exemplo.emailservice.consumer;

import com.exemplo.emailservice.dto.EmailRecordDto;
import com.exemplo.emailservice.service.EmailService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
public class EmailConsumer {

    @Autowired
    private EmailService emailService;

    @RabbitListener(queues = "${broker.queue.email.name}")
    public void listenEmailQueue(@Payload EmailRecordDto emailRecordDto) {
        System.out.println("Email recebido da fila para: " + emailRecordDto.emailTo());
        var emailModel = emailService.sendEmail(emailRecordDto);
        System.out.println("Status do envio: " + emailModel.getStatusEmail());
    }
}
