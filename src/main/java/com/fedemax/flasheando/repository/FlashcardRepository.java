package com.fedemax.flasheando.repository;

import com.fedemax.flasheando.entity.Flashcard;
import com.fedemax.flasheando.entity.Mazo;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FlashcardRepository extends JpaRepository<Flashcard, Long> {
    List<Flashcard> findByMazo(Mazo mazo);
}
