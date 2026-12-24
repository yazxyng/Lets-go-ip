package com.letsgoip.card;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class CardLoaderTest {

    @Autowired
    CardLoader cardLoader;
    @Autowired
    CardRepository cardRepository;

    @Test
    void 서버가_켜지면_카드가_저장된다() {
        assertThat(cardRepository.count()).isEqualTo(41);

        Card first = cardRepository.findById(1L).orElseThrow();
        assertThat(first.getTrack()).isEqualTo(Track.RESEARCH);
        assertThat(first.getPriority()).isEqualTo(Priority.MUST);
        assertThat(first.getDaysBeforeDeadline()).isEqualTo(30);
        assertThat(first.getMergeGroup()).isEqualTo("guide");
    }

    @Test
    void 다시_불러오면_늘어나지_않고_파일_내용으로_돌아온다() throws Exception {
        String title = cardRepository.findById(1L).orElseThrow().getTitle();
        cardRepository.saveAndFlush(new Card(1L, Track.ESSAY, Priority.EXTRA, 1, "바뀐 제목", "기준", null, null));

        cardLoader.run(null);

        assertThat(cardRepository.count()).isEqualTo(41);
        assertThat(cardRepository.findById(1L).orElseThrow().getTitle()).isEqualTo(title);
    }
}
