package pl.denys.update_service.event.avatar;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class AvatarChangedEvent {
    String avatarImageFilename;
    String user;
    String correlationId;
}