package com.dfedorino.coursemanagement.domain.module;

import com.dfedorino.coursemanagement.domain.BaseEntity;
import com.dfedorino.coursemanagement.domain.assignment.AssignmentEntity;
import com.dfedorino.coursemanagement.domain.quiz.LessonQuizEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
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
@ToString(callSuper = true, exclude = {"module", "assignments", "quiz"})
@Entity
@Table(name = "lessons")
public class LessonEntity extends BaseEntity {

    @Column(nullable = false)
    private String title;

    @Column(name = "order_index", nullable = false)
    private Integer orderIndex;

    @Column(columnDefinition = "text")
    private String content;

    @Column(name = "video_url")
    private String videoUrl;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "module_id", nullable = false)
    private ModuleEntity module;

    @OneToMany(
        mappedBy = "lesson",
        fetch = FetchType.LAZY,
        cascade = CascadeType.ALL,
        orphanRemoval = true
    )
    private List<AssignmentEntity> assignments = new ArrayList<>();

    @OneToOne(
        mappedBy = "lesson",
        optional = false,
        fetch = FetchType.EAGER, // explicit is better than implicit
        cascade = CascadeType.ALL,
        orphanRemoval = true
    )
    private LessonQuizEntity quiz;

}