package com.m15.clicknbuy.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import jakarta.mail.internet.MimeMessage;

@Service
public class OtpSender {

    @Autowired
    JavaMailSender mailSender;

    @Autowired
    TemplateEngine templateEngine;

    @Async
    public void sendOtpThruEmail(String email, int otp, String name) {

        try {

            MimeMessage message = mailSender.createMimeMessage();

            MimeMessageHelper helper = new MimeMessageHelper(message);

            helper.setFrom("bharathkumar0at0@gmail.com", "ClickNBuy");

            helper.setTo(email);

            helper.setSubject("OTP Verification");

            Context context = new Context();
            context.setVariable("name", name);
            context.setVariable("otp", otp);

            String body = templateEngine.process("email-template.html", context);

            helper.setText(body, true);

            mailSender.send(message);

            System.out.println("EMAIL SENT SUCCESSFULLY");

        } catch (Exception e) {

            System.out.println("EMAIL FAILED");
            System.out.println("OTP IS : " + otp);

            e.printStackTrace();
        }
    }

    @Async
    public void sendOtpThruMobile(Long mobile, int otp, String name) {

        System.out.println("Mobile OTP disabled");
    }
}