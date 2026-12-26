package pl.denys.service.avatar;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import pl.denys.configuration.context.CorrelationIdContextHolder;
import pl.denys.dto.avatar.AvatarUploadDTO;
import pl.denys.event.AvatarChatUploadEvent;
import pl.denys.event.AvatarUploadEvent;
import pl.denys.model.UserEntity;
import pl.denys.model.avatar.Avatar;
import pl.denys.model.chat.Chat;
import pl.denys.repository.avatar.AvatarRepository;
import pl.denys.service.chat.ChatService;
import pl.denys.util.AuthenticationContextHolderHelper;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.stream.FileImageOutputStream;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.AffineTransformOp;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.sql.Timestamp;
import java.time.Clock;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
//todo think up how to reduce tension for this microservice because of this new feature
public class AvatarService {
    private final StreamBridge streamBridge;
    private final ChatService chatService;
    private final AvatarRepository repository;

    public ResponseEntity uploadUserAvatar(AvatarUploadDTO avatarUploadDTO) {
        log.info("Uploading avatar");
        var imageFileName = UUID.randomUUID() + ".jpg";
        var outputFile = new File(imageFileName);
        compressAndPositionImageFile(avatarUploadDTO.getPositionX(), avatarUploadDTO.getPositionY(), avatarUploadDTO.getScaleX(), avatarUploadDTO.getScaleY(), avatarUploadDTO.getImgBytes(), outputFile);
        var userId = AuthenticationContextHolderHelper.getAuthentication().getName();
        var correlationId = CorrelationIdContextHolder.getCorrelationId();
        streamBridge.send("avatar-upload-out-0", new AvatarUploadEvent(userId, imageFileName, correlationId, Timestamp.from(Clock.systemUTC().instant())));
        return ResponseEntity.ok().build();
    }

    public ResponseEntity uploadAvatarToChat(MultipartFile file, Long chatId) {
        log.info("Uploading avatar to assign to chat {}", chatId);
        var imageFileName = UUID.randomUUID() + ".jpg";
        var outputFile = new File(imageFileName);
        //todo fit scaling and position parameters to method for public chat avatar uploading
//        compressAndPositionImageFile(file, outputFile);
        var userId = AuthenticationContextHolderHelper.getAuthentication().getName();
        if (chatService.isUserIdAuthorizedToAssignChatAvatar(userId, chatId)) {
            streamBridge.send("avatar-upload-out-0", new AvatarChatUploadEvent(chatId, imageFileName, Timestamp.from(Clock.systemUTC().instant())));
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("User has no authority to upload avatar for this chat");
        }
    }

    public ResponseEntity getUserAvatarImage() {
        var userId = AuthenticationContextHolderHelper.getAuthentication().getName();
        var user = new UserEntity(userId, null, null);
        log.info("Getting avatar by userId {}", userId);
        var avatar = repository.findByUserAndIsUsingTrue(user);
        log.info("Avatar has been found successfully for userId {}", avatar);
        var imageFile = new File("./" + avatar.getFileName());

        if (!imageFile.exists()) return ResponseEntity.notFound().build();

        byte[] byteArray = new byte[(int) imageFile.length()];
        try (var imageOutputStream = new FileImageOutputStream(imageFile)) {
            imageOutputStream.read(byteArray);
            return ResponseEntity.ok(byteArray);
        } catch (IOException e) {
            log.error(e.getMessage());
            throw new RuntimeException(e);
        }
    }

    public ResponseEntity getAvatarImageByFilename(String filename) {
        log.debug("Getting avatar image by filename {}", filename);
        var imageFile = new File("./" + filename);

        if (!imageFile.exists()) return ResponseEntity.notFound().build();

        byte[] byteArray = new byte[(int) imageFile.length()];
        try (var imageOutputStream = new FileImageOutputStream(imageFile)) {
            imageOutputStream.read(byteArray);
            return ResponseEntity.ok(byteArray);
        } catch (IOException e) {
            log.error(e.getMessage());
            throw new RuntimeException(e);
        }
    }

    public ResponseEntity getChatAvatarImage(Long chatId) {
        var userId = AuthenticationContextHolderHelper.getAuthentication().getName();
        var chat = new Chat();
        chat.setId(chatId);
        log.info("Getting chat avatar by userId {}", userId);
        var avatar = repository.findByChat(chat);
        log.info("Avatar has been found successfully {}", avatar);
        var imageFile = new File("./" + avatar.getFileName());

        if (!imageFile.exists()) return ResponseEntity.notFound().build();

        byte[] byteArray = new byte[(int) imageFile.length()];
        try (var imageOutputStream = new FileImageOutputStream(imageFile)) {
            imageOutputStream.read(byteArray);
            return ResponseEntity.ok(byteArray);
        } catch (IOException e) {
            log.error(e.getMessage());
            throw new RuntimeException(e);
        }
    }

    private static void compressAndPositionImageFile(Float positionX, Float positionY, Float scaleX, Float scaleY, byte[] file, File outputFile) {
        try (var outputStream = ImageIO.createImageOutputStream(outputFile)) {

            var bufferedImage = ImageIO.read(new ByteArrayInputStream(file));

            bufferedImage = resizeAndPositionImage(bufferedImage, positionX, positionY, scaleX, scaleY);

            var writerIterator = ImageIO.getImageWritersByFormatName("jpg");
            var imageWriter = writerIterator.next();


            imageWriter.setOutput(outputStream);

            var imageParams = imageWriter.getDefaultWriteParam();
            imageParams.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
            imageParams.setCompressionQuality(0.5f);

            imageWriter.write(null, new IIOImage(bufferedImage, null, null), imageParams);

            imageWriter.dispose();
            log.info("Image created and compressed");
        } catch (Exception e) {
            log.error(e.getMessage());
            throw new RuntimeException(e);
        }
    }

    private static BufferedImage resizeAndPositionImage(BufferedImage bufferedImage, Float positionX, Float positionY, Float scaleX, Float scaleY) {
        var imgHeight = bufferedImage.getHeight();
        var imgWidth = bufferedImage.getWidth();
        var imgSize = 0;

        if (imgWidth < imgHeight) {
            imgSize = (imgWidth / 64) * 64;
        } else {
            imgSize = (imgHeight / 64) * 64;
        }

        Image resultingImage = bufferedImage.getScaledInstance(imgSize, imgSize, Image.SCALE_SMOOTH);
        var outputImage = new BufferedImage(imgSize, imgSize, BufferedImage.TYPE_INT_RGB);
        var positionAndScaleTransform = new AffineTransform();
        positionAndScaleTransform.scale(scaleX, scaleY);
        positionAndScaleTransform.translate(-positionX, -positionY);
        var toCenterAt = new AffineTransform();
        toCenterAt.concatenate(positionAndScaleTransform);

        var outputImageGraphics = (Graphics2D) outputImage.getGraphics();
        outputImageGraphics.transform(toCenterAt);
        outputImageGraphics.drawImage(resultingImage, 0, 0, null);
        return outputImage;
    }

    public List<Avatar> findPrivateChatAvatarsByUserIdAndPrivateChatId(String userId, List<Long> chatIds) {
        return repository.findAllPrivateChatAvatarsByUserIdAndPrivateChatId(userId, chatIds);
    }

    public List<Avatar> findPublicChatAvatarsWhereUserIdIsMember(String userId) {
        return repository.findAllPublicChatAvatarsWhereUserIdIsMember(userId);
    }

//    public String getPrivateChatAvatarImage(String userId, Long chatId) {
//        repository.findImageFilenameByRequesterUserIdAndChatId(userId,chatId);
//    }
}
