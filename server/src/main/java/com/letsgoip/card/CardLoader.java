package com.letsgoip.card;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

/** 서버가 켜질 때 cards.json을 cards 테이블에 반영한다. 같은 id는 파일 내용으로 덮어쓴다. */
@Component
@RequiredArgsConstructor
public class CardLoader implements ApplicationRunner {

    private final CardRepository cardRepository;
    private final JsonMapper jsonMapper;

    @Override
    public void run(ApplicationArguments args) throws IOException {
        try (InputStream file = new ClassPathResource("data/cards.json").getInputStream()) {
            List<CardData> cards = jsonMapper.readValue(file, new TypeReference<>() {
            });
            cardRepository.saveAll(cards.stream().map(CardData::toCard).toList());
        }
    }

    private record CardData(Long id, Track track, Priority priority, int dDay, String title,
                            String doneCriteria, String mergeGroup, String tip) {

        Card toCard() {
            return new Card(id, track, priority, dDay, title, doneCriteria, mergeGroup, tip);
        }
    }
}
