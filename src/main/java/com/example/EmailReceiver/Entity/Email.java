package com.example.EmailReceiver.Entity;

import lombok.*;
import java.util.Date;
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Email {
    private String from;
    private String subject;
    private Date receivedDate;
    private String content;
}
