package com.example.EmailReceiver.Entity;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmailRequests {
    private String to;
    private String subject;
    private String message;
}
