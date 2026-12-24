package com.letsgoip.note;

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
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "notes", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "card_id"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Note {

    static final int MAX_LENGTH = 2000;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "card_id")
    private Card card;

    @Column(nullable = false, length = MAX_LENGTH)
    private String text;

    public Note(User user, Card card, String text) {
        this.user = user;
        this.card = card;
        this.text = text;
    }

    public void changeText(String text) {
        this.text = text;
    }
}
