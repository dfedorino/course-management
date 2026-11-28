package com.dfedorino.coursemanagement.domain.quiz;

import com.dfedorino.coursemanagement.domain.module.LessonEntity;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@ToString(callSuper = true, exclude = "lesson")
@Entity
@DiscriminatorValue("LESSON")
public class LessonQuizEntity extends QuizEntity {

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lesson_id", unique = true)
    private LessonEntity lesson;

    public LessonQuizEntity(String title, Integer timeLimit, LessonEntity lesson) {
        super(title, timeLimit);
        this.lesson = lesson;
    }
}