package africa.estore.markethub.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class MessageResponse {
    private String message;
    private String token;

    public MessageResponse(String message) {
        this.message = message;
    }
}
