package com.dfedorino.coursemanagement.domain.user;

import com.dfedorino.coursemanagement.domain.BaseEntity;
import com.dfedorino.coursemanagement.domain.assignment.SubmissionEntity;
import com.dfedorino.coursemanagement.domain.course.CourseEntity;
import com.dfedorino.coursemanagement.domain.course.EnrollmentEntity;
import com.dfedorino.coursemanagement.domain.quiz.QuizSubmissionEntity;
import com.dfedorino.coursemanagement.domain.review.CourseReviewEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true, exclude = {
    "profile",
    "coursesTaught",
    "enrollments",
    "submissions",
    "quizSubmissions",
    "courseReviews"
})
@Entity
@Table(name = "users")
public class UserEntity extends BaseEntity {

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String email;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    @OneToOne(
        mappedBy = "user",
        optional = false,
        fetch = FetchType.LAZY, // TODO: verify it's lazy indeed
        cascade = CascadeType.ALL,
        orphanRemoval = true
    )
    private ProfileEntity profile;

    // TODO: consider hierarchy

    @OneToMany(mappedBy = "teacher", fetch = FetchType.LAZY)
    private List<CourseEntity> coursesTaught = new ArrayList<>();

    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
    private List<EnrollmentEntity> enrollments = new ArrayList<>();

    @OneToMany(mappedBy = "student", fetch = FetchType.LAZY)
    private List<SubmissionEntity> submissions = new ArrayList<>();

    @OneToMany(mappedBy = "student", fetch = FetchType.LAZY)
    private List<QuizSubmissionEntity> quizSubmissions = new ArrayList<>();

    @OneToMany(mappedBy = "student", fetch = FetchType.LAZY)
    private List<CourseReviewEntity> courseReviews = new ArrayList<>();
}
