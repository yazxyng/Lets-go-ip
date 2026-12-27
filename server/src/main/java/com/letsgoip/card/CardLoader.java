package com.letsgoip.card;

import jakarta.persistence.EntityManager;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

/**
 * cards.json을 cards 테이블에 반영한다. 같은 id는 파일 내용으로 덮어쓴다.
 *
 * <p>카드 없이 응답하는 일이 없도록, 서버가 요청을 받기 전에 끝낸다.
 */
@Component
@RequiredArgsConstructor
public class CardLoader implements SmartInitializingSingleton {

    private final CardRepository cardRepository;
    private final EntityManager entityManager;
    private final TransactionTemplate transactionTemplate;
    private final JsonMapper jsonMapper;

    @Override
    public void afterSingletonsInstantiated() {
        load();
    }

    void load() {
        List<Card> cards = readFile();
        transactionTemplate.executeWithoutResult(status -> {
            // DB가 멀리 있으면 한 장씩 조회하는 시간이 길어서, 저장된 카드를 한 번에 읽어 둔다.
            Set<Long> savedIds = cardRepository.findAll().stream().map(Card::getId).collect(Collectors.toSet());
            for (Card card : cards) {
                if (savedIds.contains(card.getId())) {
                    entityManager.merge(card);
                } else {
                    entityManager.persist(card);
                }
            }
        });
    }

    private List<Card> readFile() {
        try (InputStream file = new ClassPathResource("data/cards.json").getInputStream()) {
            List<CardData> cards = jsonMapper.readValue(file, new TypeReference<>() {
            });
            return cards.stream().map(CardData::toCard).toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private record CardData(Long id, Track track, Priority priority, int dDay, String title,
                            String doneCriteria, String mergeGroup, String tip) {

        Card toCard() {
            return new Card(id, track, priority, dDay, title, doneCriteria, mergeGroup, tip);
        }
    }
}
