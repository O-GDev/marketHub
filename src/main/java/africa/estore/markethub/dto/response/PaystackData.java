package africa.estore.markethub.dto.response;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class PaystackData {
    private String authorization_url;
    private String access_code;
    private String reference;

    public String getAuthorizationUrl() { return authorization_url; }
    public String getAccessCode() { return access_code; }
}
