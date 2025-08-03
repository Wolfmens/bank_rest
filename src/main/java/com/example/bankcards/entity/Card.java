package com.example.bankcards.entity;

import com.example.bankcards.enums.StatusCard;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Comment;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;
import org.springframework.data.annotation.CreatedDate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Card {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "card_number")
    @Comment(value = "Зашифрованный Номер карты")
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private String cardNumber;

    @Column(name = "card_mask")
    @Comment(value = "Маска карты")
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private String cardMask;

    @ManyToOne(fetch = FetchType.LAZY,cascade = {CascadeType.PERSIST, CascadeType.MERGE,CascadeType.REFRESH})
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "validity_мonth")
    @Comment(value = "Срок действия месяц")
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private String validityMonth;

    @Column(name = "validity_year")
    @Comment(value = "Срок действия год")
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private String validityYear;

    @Column(name = "status")
    @Comment(value = "Статус активности карты")
    @Enumerated(value = EnumType.STRING)
    private StatusCard status;

    @Column(name = "balance")
    @Comment(value = "Баланс карты")
    @JdbcTypeCode(SqlTypes.DECIMAL)
    private BigDecimal balance;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updateAt;
}
