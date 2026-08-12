package com.example.EmailReceiver.Controller;

import com.example.EmailReceiver.Entity.Email;
import com.example.EmailReceiver.Service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class EmailController {
    @Autowired
    EmailService emailService;
    @GetMapping("/")
    public String inbox(Model model){
        List<Email> emailList = emailService.getEmails();
        model.addAttribute("emailList",emailList);
        return "Inbox";
    }
}
