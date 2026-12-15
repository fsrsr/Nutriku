package com.nutriku.edukasi.repository;

import com.nutriku.edukasi.entity.HasilQuiz;
import com.nutriku.edukasi.entity.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Akses data hasil quiz.
 */
public interface HasilQuizRepository extends JpaRepository<HasilQuiz, Long> {

    /**
     * @param quiz quiz yang dikerjakan
     * @return semua hasil untuk quiz tersebut, dipakai sebelum modulnya dihapus admin
     */
    List<HasilQuiz> findByQuiz(Quiz quiz);
}
