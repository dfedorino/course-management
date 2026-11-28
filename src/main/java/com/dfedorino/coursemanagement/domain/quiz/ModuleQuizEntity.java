package com.dfedorino.coursemanagement.domain.quiz;

import com.dfedorino.coursemanagement.domain.module.ModuleEntity;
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
@ToString(callSuper = true, exclude = "module")
@Entity
@DiscriminatorValue("MODULE")
public class ModuleQuizEntity extends QuizEntity {

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "module_id", unique = true)
    private ModuleEntity module;

    public ModuleQuizEntity(String title, Integer timeLimit, ModuleEntity module) {
        super(title, timeLimit);
        this.module = module;
    }
}