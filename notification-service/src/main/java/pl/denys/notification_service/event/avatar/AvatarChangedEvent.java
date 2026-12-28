package pl.denys.notification_service.event.avatar;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class AvatarChangedEvent {
    String imageFileName;
    String userId;
    String correlationId;
}
