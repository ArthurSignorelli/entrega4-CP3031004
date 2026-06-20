package com.exemplo.emailservice.entity;

import com.exemplo.emailservice.enums.StatusEmail;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "emails")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EmailModel {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID emailId;

    private UUID userId;

    private String emailFrom;

    @Column(nullable = false)
    private String emailTo;

    @Column(nullable = false)
    private String subject;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String text;

    private LocalDateTime sendDateEmail;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusEmail statusEmail;
}
