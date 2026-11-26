package com.example.md3.models.dto.req;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.lang.annotation.*;

@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ImageFile.Validator.class)
@Documented
public @interface ImageFile {
    String message() default "Hình ảnh bản thiết kế phải là file ảnh có đuôi jpg, jpeg, png, gif hoặc webp";

    String requiredMessage() default "Hình ảnh bản thiết kế không được để trống";

    boolean required() default true;

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    class Validator implements ConstraintValidator<ImageFile, MultipartFile> {
        private boolean required;
        private String requiredMessage;

        @Override
        public void initialize(ImageFile annotation) {
            this.required = annotation.required();
            this.requiredMessage = annotation.requiredMessage();
        }

        @Override
        public boolean isValid(MultipartFile file, ConstraintValidatorContext context) {
            if (file == null || file.isEmpty()) {
                if (!required) {
                    return true;
                }
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate(requiredMessage).addConstraintViolation();
                return false;
            }
            String contentType = file.getContentType();
            String name = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
            boolean validType = contentType != null && contentType.startsWith("image/");
            boolean validExt = name.matches(".*\\.(jpg|jpeg|png|gif|webp)$");
            return validType && validExt && hasImageSignature(file);
        }

        private boolean hasImageSignature(MultipartFile file) {
            byte[] h = new byte[12];
            try (InputStream in = file.getInputStream()) {
                if (in.readNBytes(h, 0, h.length) < 12) {
                    return false;
                }
            } catch (IOException e) {
                return false;
            }
            boolean jpeg = (h[0] & 0xFF) == 0xFF && (h[1] & 0xFF) == 0xD8 && (h[2] & 0xFF) == 0xFF;
            boolean png = (h[0] & 0xFF) == 0x89 && h[1] == 'P' && h[2] == 'N' && h[3] == 'G';
            boolean gif = h[0] == 'G' && h[1] == 'I' && h[2] == 'F' && h[3] == '8';
            boolean webp = h[0] == 'R' && h[1] == 'I' && h[2] == 'F' && h[3] == 'F'
                    && h[8] == 'W' && h[9] == 'E' && h[10] == 'B' && h[11] == 'P';
            return jpeg || png || gif || webp;
        }
    }
}
