package com.bankaudit.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import java.util.Properties;

@Configuration
public class EmailConfig {

    @Autowired
    private Environment environment;

    @Bean
    public JavaMailSender javaMailSender() {
        JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
        mailSender.setHost(environment.getProperty("email.host"));
        mailSender.setPort(Integer.parseInt(environment.getProperty("email.port", "587")));
        mailSender.setUsername(environment.getProperty("email.user"));
        mailSender.setPassword(environment.getProperty("email.pass"));

        Properties props = mailSender.getJavaMailProperties();
        props.put("mail.transport.protocol", environment.getProperty("email.protocol", "smtp"));
        props.put("mail.smtp.auth", environment.getProperty("email.auth", "true"));
        props.put("mail.smtp.starttls.enable", environment.getProperty("email.starttls.enable", "true"));

        return mailSender;
    }
}
