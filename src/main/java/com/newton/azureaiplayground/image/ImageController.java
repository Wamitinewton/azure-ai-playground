package com.newton.azureaiplayground.image;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.NotSupportedException;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.content.Media;
import org.springframework.ai.image.ImageModel;
import org.springframework.ai.image.ImageOptionsBuilder;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.ai.image.ImageResponse;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/images")
public class ImageController {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final ChatClient chatClient;
    private final ImageUploadService imageUploadService;
    private ImageModel imageModel;

    public ImageController(ChatClient.Builder chatClientBuilder,
                           Optional<ImageModel> imageModel,
                           ImageUploadService imageUploadService) {
        this.chatClient = chatClientBuilder
                .defaultAdvisors(new SimpleLoggerAdvisor())
                .build();

        imageModel.ifPresent(model -> this.imageModel = model);
        this.imageUploadService = imageUploadService;
    }

    @PostMapping("/upload")
    public ResponseEntity<Map<String, String>> uploadImage(@RequestParam("file") MultipartFile file) {
        try {
            String imageId = imageUploadService.uploadImage(file);
            Map<String, String> response = new HashMap<>();
            response.put("imageId", imageId);
            response.put("message", "Image uploaded successfully");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        } catch (IOException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to upload image");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @GetMapping("/describe/{imageId}")
    public ResponseEntity<List<Item>> describeUploadedImage(@PathVariable String imageId) {
        try {
            if (!imageUploadService.imageExists(imageId)) {
                return ResponseEntity.notFound().build();
            }

            Media media = imageUploadService.getImageAsMedia(imageId);

            UserMessage um = UserMessage.builder()
                    .text("""
                            List all items you see on the image and define their category.
                            Return items inside the JSON array in RFC8259 compliant JSON format.
                            """)
                    .media(media)
                    .build();

            List<Item> items = this.chatClient.prompt(new Prompt(um))
                    .call()
                    .entity(new ParameterizedTypeReference<>() {
                    });

            return ResponseEntity.ok(items);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/view/{imageId}")
    public ResponseEntity<byte[]> viewImage(@PathVariable String imageId) {
        try {
            if (!imageUploadService.imageExists(imageId)) {
                return ResponseEntity.notFound().build();
            }

            byte[] imageData = imageUploadService.getImageData(imageId);
            return ResponseEntity.ok()
                    .contentType(MediaType.IMAGE_PNG)
                    .body(imageData);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // for this you the need DALL-E model
    @GetMapping(value = "/generate/{object}", produces = MediaType.IMAGE_PNG_VALUE)
    public byte[] generate(@PathVariable String object) throws IOException, NotSupportedException {
        if(imageModel == null)
            throw new NotSupportedException("Image model is not supported");

        ImageResponse ir = imageModel.call(new ImagePrompt("Generate an image with " + object,
                ImageOptionsBuilder.builder()
                        .height(1024)
                        .width(1024)
                        .N(1)
                        .responseFormat("url")
                        .build()));

        String url = ir.getResult().getOutput().getUrl();
        UrlResource resource = new  UrlResource(url);

        return resource.getContentAsByteArray();
    }
}
