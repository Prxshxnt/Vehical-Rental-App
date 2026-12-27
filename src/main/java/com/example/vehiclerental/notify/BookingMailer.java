package com.example.vehiclerental.notify;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.transaction.event.TransactionalEventListener;

@Configuration
public class BookingMailer {
    private static final String QUEUE = "booking-emails";

    @Bean Queue bookingQueue() { return new Queue(QUEUE, true); }
    @Bean Jackson2JsonMessageConverter converter() { return new Jackson2JsonMessageConverter(); }

    private final org.springframework.beans.factory.ObjectProvider<RabbitTemplate> rabbit;
    private final JavaMailSender mail;

    public BookingMailer(org.springframework.beans.factory.ObjectProvider<RabbitTemplate> rabbit, JavaMailSender mail) {
        this.rabbit = rabbit; this.mail = mail;
    }

    // runs only after the booking is committed
    @TransactionalEventListener
    public void publish(BookingEmail email) { rabbit.getObject().convertAndSend(QUEUE, email); }

    @RabbitListener(queues = QUEUE)
    public void send(BookingEmail email) {
        var m = new SimpleMailMessage();
        m.setFrom("no-reply@rental.local");
        m.setTo(email.to());
        m.setSubject("Your vehicle booking");
        m.setText(email.text());
        mail.send(m);
    }
}
