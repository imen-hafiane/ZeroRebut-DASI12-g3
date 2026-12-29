package tn.esprit.zerorebut.signalements.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

public record PreuveRequest(
        @NotBlank @Size(max = 2048)
        @URL @Pattern(regexp = "https?://[^/\\s?#]+\\S*", message = "Une URL HTTP ou HTTPS est attendue")
        String urlFichier,
        @NotBlank @Pattern(regexp = "image/(jpeg|png|webp)", message = "Formats acceptés JPEG, PNG ou WebP")
        String typeFichier
) {}
