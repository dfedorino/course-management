package com.dfedorino.coursemanagement.domain.quiz;

import com.dfedorino.coursemanagement.domain.BaseEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@ToString(callSuper = true, exclude = {"questions", "quizSubmissions"})
@Entity
@Table(name = "quizzes")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "quiz_type", discriminatorType = DiscriminatorType.STRING)
public abstract class QuizEntity extends BaseEntity {

    @Column(nullable = false)
    private String title;

    @Column(name = "time_limit")
    private Integer timeLimit;

    @OneToMany(mappedBy = "quiz", fetch = FetchType.LAZY,
        cascade = CascadeType.ALL, orphanRemoval = true)
    private List<QuestionEntity> questions = new ArrayList<>();

    @OneToMany(
        mappedBy = "quiz",
        fetch = FetchType.LAZY,
        cascade = CascadeType.ALL,
        orphanRemoval = true
    )
    private List<QuizSubmissionEntity> quizSubmissions = new ArrayList<>();

    protected QuizEntity(String title, Integer timeLimit) {
        this.title = title;
        this.timeLimit = timeLimit;
    }
}