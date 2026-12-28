package pl.denys.model.extra;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.denys.model.UserEntity;

@Data
@Entity
@Table(name = "user_extra", schema = "private")
@NoArgsConstructor
@AllArgsConstructor
public class UserExtra {
    @Id
    @OneToOne
    @JoinColumn(name = "user_id")
    private UserEntity user;
    @Column(name = "bio", length = 300)
    private String bio;

    @Override
    public String toString() {
        return "UserExtra{" +
                "bio='" + bio + '\'' +
                '}';
    }
}
