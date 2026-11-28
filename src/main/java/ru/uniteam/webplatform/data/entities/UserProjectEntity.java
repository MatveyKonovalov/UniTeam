package ru.uniteam.webplatform.data.entities;


import ru.uniteam.models.users.ProjectRole;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "users_projects",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_user_project",
                columnNames = {"user_id", "project_id"}))
@Getter
public class UserProjectEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    @Setter
    private UserEntity userEntity;

    @ManyToOne
    @JoinColumn(name = "project_id", nullable = false)
    @Setter
    private ProjectEntity projectEntity;


    @Column(name = "role", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    @Setter
    private ProjectRole projectRole;

    @Column(name = "joining_time")
    private final LocalDateTime joiningTime = LocalDateTime.now();

    @OneToMany(mappedBy = "userProjectEntity", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProjectTaskEntity> tasks = new ArrayList<>();

    public UserProjectEntity() {
    }

    public UserProjectEntity(UserEntity userEntity, ProjectEntity projectEntity, ProjectRole projectRole) {
        this.userEntity = userEntity;
        this.projectEntity = projectEntity;
        this.projectRole = projectRole;
    }


    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UserProjectEntity that)) return false;
        return id != null && id.equals(that.id);
    }

    @Override
    public String toString() {
        return "UserProjectEntity(" +
                "id=" + id +
                ", userEntity=" + userEntity +
                ", projectEntity=" + projectEntity +
                ", projectRole=" + projectRole +
                ", joiningTime=" + joiningTime +
                ')';
    }
}
