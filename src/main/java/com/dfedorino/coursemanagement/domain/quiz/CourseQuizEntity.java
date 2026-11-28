package com.dfedorino.coursemanagement.domain.quiz;

import com.dfedorino.coursemanagement.domain.course.CourseEntity;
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
@ToString(callSuper = true, exclude = "course")
@Entity
@DiscriminatorValue("COURSE")
public class CourseQuizEntity extends QuizEntity {

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", unique = true)
    private CourseEntity course;

    public CourseQuizEntity(String title, Integer timeLimit, CourseEntity course) {
        super(title, timeLimit);
        this.course = course;
    }
}