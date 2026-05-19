package com.myclass.service;

import com.myclass.entity.StudentEntity;
import com.myclass.entity.TeacherEntity;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class MailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${mail.cc}")
    private String cc;

    @Value("${mail.bcc}")
    private String bcc;

    @Value("${spring.mail.username}")
    private String from;

    public void sendMailForTeacherRegistration(TeacherEntity teacher){
        if(teacher == null || teacher.getMailId() == null){
            throw new IllegalArgumentException("Teacher or email can't be null");
        }

        String name = teacher.getName();
        String subject = "Registration Successful - "+teacher.getRegistrationNumber();

        String message = "<html><body>"
                + "<h2>Registration Successful.</h2>"
                + "<p>Dear " + name + ",</p>"

                + "<p>Congratulations!</p>"
                + "<p>You have been successfully admitted to our institution. Below are your admission details:</p>"

                + "<table style='border-collapse: collapse;'>"
                + "<tr><td><b>Registration Number:</b></td><td>" + teacher.getRegistrationNumber() + "</td></tr>"
                + "<tr><td><b>Full Name:</b></td><td>" + name + "</td></tr>"
//                + "<tr><td><b>Course:</b></td><td>" +
//                (teacher.getCourse() != null ? student.getCourse().getCourseName() : "N/A") + "</td></tr>"
                + "<tr><td><b>Department:</b></td><td>" +
                (teacher.getDepartment() != null ? teacher.getDepartment().getDepartmentName() : "N/A") + "</td></tr>"
//                + "<tr><td><b>Class:</b></td><td>" +
//                (student.getStudentClass() != null ? student.getStudentClass().getName() : "N/A") + "</td></tr>"
                + "<tr><td><b>Admission Date:</b></td><td>" + teacher.getCreatedAt() + "</td></tr>"
                + "</table>"

                + "<br/>"
                + "<p>Please keep this information safe for future reference.</p>"

                + "<p>If you have any questions, feel free to contact the administration office.</p>"

                + "<br/>"
                + "<p>Best Regards,<br/>"
                + "<b>Track My Class Team</b></p>"

                + "</body></html>";

        sendMimeMail(teacher.getMailId(), subject, message);


    }

    public void sendMailForStudentAdmission(StudentEntity student) {

        if (student == null || student.getEmail() == null) {
            throw new IllegalArgumentException("Student or email cannot be null");
        }

        String fullName = student.getFirstName() + " " +
                (student.getMiddleName() != null ? student.getMiddleName() + " " : "") +
                student.getLastName();

        String registrationNumber = student.getRegistrationNumber();

        String subject = "Admission Confirmation & Account Access - " + registrationNumber;

        String message = "<html><body>"
                + "<h2>Admission Confirmation</h2>"

                + "<p>Dear " + fullName + ",</p>"

                + "<p><b>Congratulations!</b></p>"
                + "<p>You have been successfully admitted to our institution. Below are your admission details:</p>"

                + "<table style='border-collapse: collapse;'>"
                + "<tr><td><b>Registration Number:</b></td><td>" + registrationNumber + "</td></tr>"
                + "<tr><td><b>Full Name:</b></td><td>" + fullName + "</td></tr>"
                + "<tr><td><b>Course:</b></td><td>" +
                (student.getCourse() != null ? student.getCourse().getCourseName() : "N/A") + "</td></tr>"
                + "<tr><td><b>Department:</b></td><td>" +
                (student.getDepartment() != null ? student.getDepartment().getDepartmentName() : "N/A") + "</td></tr>"
                + "<tr><td><b>Admission Date:</b></td><td>" + student.getAdmissionDate() + "</td></tr>"
                + "</table>"

                + "<br/>"
                + "<h3>Account Access Information</h3>"
                + "<p><b>Username:</b> " + registrationNumber + "</p>"

                + "<p>Your account has been created successfully.</p>"

                + "<p><b>First-Time Login Password:</b> Your Date of Birth (DOB) in <b>ddMMyyyy format</b>.</p>"

                + "<p style='color:red;'><b>Important:</b> This password is valid for <b>first login only</b>. "
                + "You must change your password immediately after logging in.</p>"

                + "<br/>"
                + "<p><b>Login here:</b> "
                + "<a href='http://localhost:3000/login'>Click to Login</a></p>"

                + "<p>If you are unable to log in, you can reset your password using the link below:</p>"
                + "<p><a href='http://localhost:3000/forgot-password'>Reset Password</a></p>"

                + "<br/>"
                + "<p>Please do not share your login credentials with anyone.</p>"

                + "<br/>"
                + "<p>Best Regards,<br/>"
                + "<b>Track My Class Team</b></p>"

                + "</body></html>";

        sendMimeMail(student.getEmail(), subject, message);
    }

//    public void sendMailForStudentAdmission(StudentEntity student){
//        if (student == null || student.getEmail() == null) {
//            throw new IllegalArgumentException("Student or email cannot be null");
//        }
//
//        String fullName = student.getFirstName() + " " +
//                (student.getMiddleName() != null ? student.getMiddleName() + " " : "") +
//                student.getLastName();
//
//        String subject = "Admission Confirmation - " + student.getRegistrationNumber();
//
//        String message = "<html><body>"
//                + "<h2>Admission Confirmation</h2>"
//                + "<p>Dear " + fullName + ",</p>"
//
//                + "<p>Congratulations!</p>"
//                + "<p>You have been successfully admitted to our institution. Below are your admission details:</p>"
//
//                + "<table style='border-collapse: collapse;'>"
//                + "<tr><td><b>Registration Number:</b></td><td>" + student.getRegistrationNumber() + "</td></tr>"
//                + "<tr><td><b>Full Name:</b></td><td>" + fullName + "</td></tr>"
//                + "<tr><td><b>Course:</b></td><td>" +
//                (student.getCourse() != null ? student.getCourse().getCourseName() : "N/A") + "</td></tr>"
//                + "<tr><td><b>Department:</b></td><td>" +
//                (student.getDepartment() != null ? student.getDepartment().getDepartmentName() : "N/A") + "</td></tr>"
//                + "<tr><td><b>Class:</b></td><td>" +
//                (student.getStudentClass() != null ? student.getStudentClass().getName() : "N/A") + "</td></tr>"
//                + "<tr><td><b>Admission Date:</b></td><td>" + student.getAdmissionDate() + "</td></tr>"
//                + "</table>"
//
//                + "<br/>"
//                + "<p>Please keep this information safe for future reference.</p>"
//
//                + "<p>If you have any questions, feel free to contact the administration office.</p>"
//
//                + "<br/>"
//                + "<p>Best Regards,<br/>"
//                + "<b>Track My Class Team</b></p>"
//
//                + "</body></html>";
//
//        sendMimeMail(student.getEmail(), subject, message);
//
//    }

    public void sendOtpMail(String email, String otp) {
        if (email == null || otp == null) {
            throw new IllegalArgumentException("Email or OTP cannot be null");
        }
        log.info("Sending mail to email: {}",maskEmail(email));

        String subject = "Password Reset OTP - Track My Class";

        String message = "<html><body>"
                + "<h2>Password Reset Request</h2>"

                + "<p>Dear User,</p>"

                + "<p>We received a request to reset your password.</p>"

                + "<p>Your One-Time Password (OTP) is:</p>"
                + "<h1 style='color: #2e6c80;'>" + otp + "</h1>"

                + "<p><b>Note:</b> This OTP is valid for <b>10 minutes</b> only.</p>"

                + "<p>If you did not request this, please ignore this email.</p>"

                + "<br/>"
                + "<p>Best Regards,<br/>"
                + "<b>Track My Class Team</b></p>"

                + "</body></html>";

        sendMimeMail(email, subject, message);
    }

    public void sendMail(String to, String subject, String message){

        try {
            SimpleMailMessage simpleMailMessage = new SimpleMailMessage();

            simpleMailMessage.setTo(to);
            simpleMailMessage.setFrom(this.from);
            simpleMailMessage.setCc(this.cc);
            simpleMailMessage.setBcc(this.bcc);
            simpleMailMessage.setSubject(subject);
            simpleMailMessage.setText(message);

            mailSender.send(simpleMailMessage);

            String mailId = maskEmail(to);
            log.info("Mail sent successfully to: {}", mailId);
        }catch (Exception e){
            log.warn("Exception while sending mail to mail Id: {}",maskEmail(to));
        }
    }

    public void sendMimeMail(String to, String subject, String message){
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true);

            helper.setTo(to);
            helper.setFrom(this.from);
            helper.setCc(this.cc);
            helper.setSubject(subject);
            helper.setText(message, true); // true = HTML

            mailSender.send(mimeMessage);
            String mailId = maskEmail(to);
            log.info("Mail sent successfully to: {}", mailId);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send admission email", e);
        }
    }

    public String maskEmail(String email) {
        try {
            int atIndex = email.indexOf("@");
            String name = email.substring(0, atIndex);
            String domain = email.substring(atIndex);

            if (name.length() <= 2) {
                return name.charAt(0) + "*" + domain;
            }

            StringBuilder masked = new StringBuilder();
            masked.append(name.charAt(0));

            for (int i = 1; i < name.length() - 1; i++) {
                masked.append("*");
            }

//          both do the same work
//        masked.append("*".repeat(name.length() - 2));

            masked.append(name.charAt(name.length() - 1));

            return masked.toString() + domain;
        } catch (Exception e) {
            log.warn("Exception occurred while masking the mail id, due to: {}",e.getMessage());
            return email;
        }
    }




}
