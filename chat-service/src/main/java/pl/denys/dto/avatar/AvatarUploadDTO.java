package pl.denys.dto.avatar;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AvatarUploadDTO {
    byte[] imgBytes;
    Float scaleX;
    Float scaleY;
    Float positionX;
    Float positionY;
}
