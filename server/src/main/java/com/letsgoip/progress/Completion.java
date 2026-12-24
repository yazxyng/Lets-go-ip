package com.letsgoip.progress;

import com.letsgoip.card.Card;
import com.letsgoip.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "completions", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "card_id"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Completion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "card_id")
    private Card card;

    @Column(nullable = false)
    private LocalDate doneDate;

    public Completion(User user, Card card, LocalDate doneDate) {
        this.user = user;
        this.card = card;
        this.doneDate = doneDate;
    }
}
