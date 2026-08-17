package com.example.EmailReceiver.Controller;

import com.example.EmailReceiver.Entity.Email;
import com.example.EmailReceiver.Entity.EmailRequests;
import com.example.EmailReceiver.Service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Controller
public class EmailController {
    @Autowired
    EmailService emailService;
    private RestTemplate restTemplate;

    public EmailController(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @GetMapping("/")
    public String inbox(Model model){
        List<Email> emailList = emailService.getEmails();
        model.addAttribute("emailList",emailList);
        return "Inbox";
    }
    @PostMapping("/sendmail")
    public String sendMail(@ModelAttribute EmailRequests emailRequests, Model model){
        try {
            String url = "http://localhost:8080/sendmail";
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<EmailRequests> httpEntity = new HttpEntity<>(emailRequests,headers);
            ResponseEntity<String> response = restTemplate.postForEntity(url,httpEntity,String.class);
            if(response.getStatusCode() == HttpStatus.OK){
                model.addAttribute("success","Email Sent Successfully");
            }
            else{
                model.addAttribute("failed","Failed to send an email");
            }
        } catch (Exception e) {
            model.addAttribute("Error message","Process failed");
        }
        return "inbox";
    }
}
