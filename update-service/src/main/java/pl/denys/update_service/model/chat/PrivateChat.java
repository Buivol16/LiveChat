package pl.denys.update_service.model.chat;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.ToString;

import java.sql.Timestamp;

@Data
@Entity
@Table(name = "chats", schema = "private")
@ToString
public class PrivateChat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "creator_id", nullable = false)
    private String creator;
    @Column(name = "created_at", nullable = false)
    private Timestamp createdAt;
    @Column(name = "partner_id", nullable = false)
    private String partnerId;
    @Column(name = "deleted_for_creator", nullable = false)
    private Boolean deletedForCreator;
    @Column(name = "deleted_for_partner", nullable = false)
    private Boolean deletedForPartner;
}
