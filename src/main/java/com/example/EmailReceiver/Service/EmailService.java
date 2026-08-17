package com.example.EmailReceiver.Service;

import com.example.EmailReceiver.Entity.Email;
import jakarta.annotation.PostConstruct;
import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMultipart;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class EmailService {
   @Value("${mail.username}")
    private String username;

   @Value("${mail.password}")
   private String password;
    private List<Email> allEmails = new ArrayList<>();
    private int lastMessageCount = -1;
    private boolean initialFetch = false;
    private void fetchAllMails(){
        try {
            Properties props = new Properties();
            props.put("mail.store.protocol", "imap");
            props.put("mail.imap.host", "imap.gmail.com");
            props.put("mail.imap.port", "993");
            props.put("mail.imap.ssl.enable", "true");

            Session session = Session.getInstance(props);
            Store store = session.getStore("imap");
            store.connect("imap.gmail.com", user, password);

            Folder inboxFolder = store.getFolder("INBOX");
            inboxFolder.open(Folder.READ_ONLY);



            Message[] allMails = inboxFolder.getMessages();
            System.out.println("Initial Fetch Total mails Count "+allMails.length);
            Folder[] folders = store.getDefaultFolder().list("*");
            for(Folder folder : folders){
                System.out.println(folder.getFullName());
            }
            for(Message message : allMails){
                Email email = new Email();
                email.setFrom(InternetAddress.toString(message.getFrom()));
                email.setSubject(message.getSubject());
                email.setReceivedDate(message.getReceivedDate());
                email.setContent(getTextFromMessage(message));
            allEmails.add(email);
            }
            lastMessageCount = inboxFolder.getMessageCount();
            System.out.println("Last Message Count : " + lastMessageCount);

            inboxFolder.close(false);
            store.close();
        }
        catch (Exception e){
            System.out.println("Error fetching mails" + e.getMessage());
        }

    }
    @Scheduled(fixedRate = 10000)
    private void newlyReceivedMails(){
        if(!initialFetch){
            initialMails();
            return;
        }
        try{
            Properties props = new Properties();
            props.put("mail.store.protocol", "imap");
            props.put("mail.imap.host", "imap.gmail.com");
            props.put("mail.imap.port", "993");
            props.put("mail.imap.ssl.enable", "true");

            Session session = Session.getInstance(props);
            Store store = session.getStore("imap");
            store.connect("imap.gmail.com", "bunnydevswe@gmail.com", "ebldoqtbpvnszhht");

            Folder inboxFolder = store.getFolder("INBOX");
            inboxFolder.open(Folder.READ_ONLY);


            int currentMailCount = inboxFolder.getMessageCount();
            if(currentMailCount>lastMessageCount){
                Message[] newMails = inboxFolder.getMessages(lastMessageCount+1,currentMailCount);
                System.out.println("New Mails Count " + newMails.length);
            for(Message message : newMails){
                Email email = new Email();
                email.setFrom(InternetAddress.toString(message.getFrom()));
                email.setSubject(message.getSubject());
                email.setReceivedDate(message.getReceivedDate());
                email.setContent(getTextFromMessage(message));
                allEmails.add(0,email);
            }
            lastMessageCount = currentMailCount;
            }
            else{
                System.out.println("No new Mails Found");
            }
            inboxFolder.close(false);
            store.close();
        } catch (Exception e) {
            System.out.println("Error in Fetching new mails" + e.getMessage());
        }
    }
    @PostConstruct
    private void initialMails(){
        fetchAllMails();
        initialFetch = true;
    }
    public String getTextFromMessage(Message message) throws Exception{
        if(message.isMimeType("text/plain")){
            return message.getContentType().toString();
        }
        else if(message.isMimeType("multipart /*")){
            MimeMultipart mimeMultipart = (MimeMultipart)message.getContent();
            return getTextFromMimeMultipart(mimeMultipart);
        }
        return "";
    }
    public String getTextFromMimeMultipart(MimeMultipart mimeMultipart) throws Exception{
        StringBuilder builder = new StringBuilder();
        for(int i = 0; i<mimeMultipart.getCount(); i++){
            BodyPart bodyPart = mimeMultipart.getBodyPart(i);
            if(bodyPart.isMimeType("text/plain")){
                builder.append(bodyPart.getContent());
            }
        }
        return builder.toString();
    }
    public List<Email> getEmails(){
        return allEmails;
    }
}
