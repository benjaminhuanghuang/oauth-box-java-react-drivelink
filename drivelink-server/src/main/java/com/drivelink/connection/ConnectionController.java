package com.drivelink.connection;

import com.drivelink.auth.CurrentUserResolver;
import com.drivelink.box.BoxApiClient;
import com.drivelink.box.BoxOAuthClient;
import com.drivelink.box.BoxTokenResponse;
import com.drivelink.box.BoxUserInfo;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.net.URI;
import java.security.Principal;
import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/connections")
public class ConnectionController {

    private static final String OAUTH_STATE_SESSION_KEY = "box.oauth.state";

    private final BoxConnectionRepository connectionRepository;
    private final BoxConnectionService connectionService;
    private final BoxOAuthClient boxOAuthClient;
    private final BoxApiClient boxApiClient;
    private final CurrentUserResolver currentUserResolver;
    private final String frontendUrl;

    public ConnectionController(
            BoxConnectionRepository connectionRepository,
            BoxConnectionService connectionService,
            BoxOAuthClient boxOAuthClient,
            BoxApiClient boxApiClient,
            CurrentUserResolver currentUserResolver,
            @Value("${drivelink.frontend-url}") String frontendUrl) {
        this.connectionRepository = connectionRepository;
        this.connectionService = connectionService;
        this.boxOAuthClient = boxOAuthClient;
        this.boxApiClient = boxApiClient;
        this.currentUserResolver = currentUserResolver;
        this.frontendUrl = frontendUrl;
    }

    @GetMapping
    public ConnectionStatusResponse status(Principal principal) {
        UUID userId = userId(principal);
        Optional<BoxConnection> connection = connectionRepository.findByUserId(userId);
        return connection
                .map(c -> new ConnectionStatusResponse(c.getStatus().name(), c.getBoxUserId()))
                .orElse(new ConnectionStatusResponse("NOT_CONNECTED", null));
    }

    @GetMapping("/authorize-url")
    public AuthorizeUrlResponse authorizeUrl(HttpSession session) {
        String state = UUID.randomUUID().toString();
        session.setAttribute(OAUTH_STATE_SESSION_KEY, state);
        return new AuthorizeUrlResponse(boxOAuthClient.authorizeUrl(state));
    }

    @GetMapping("/callback")
    public ResponseEntity<Void> callback(
            @RequestParam String code,
            @RequestParam String state,
            HttpServletRequest request,
            Principal principal) {
        Object expectedState = request.getSession().getAttribute(OAUTH_STATE_SESSION_KEY);
        if (expectedState == null || !expectedState.equals(state)) {
            return redirectTo(frontendUrl + "/connections?error=invalid_state");
        }
        request.getSession().removeAttribute(OAUTH_STATE_SESSION_KEY);

        BoxTokenResponse tokens = boxOAuthClient.exchangeCodeForTokens(code);
        BoxUserInfo boxUser = boxApiClient.getCurrentUser(tokens.accessToken());
        connectionService.createConnection(userId(principal), boxUser.id(), tokens);
        return redirectTo(frontendUrl + "/connections?connected=true");
    }

    private ResponseEntity<Void> redirectTo(String location) {
        return ResponseEntity.status(302).location(URI.create(location)).build();
    }

    @DeleteMapping
    public ResponseEntity<Void> disconnect(Principal principal) {
        connectionRepository.findByUserId(userId(principal)).ifPresent(BoxConnection::revoke);
        return ResponseEntity.noContent().build();
    }

    private UUID userId(Principal principal) {
        return currentUserResolver.resolveId(principal);
    }

    public record ConnectionStatusResponse(String status, String boxUserId) {
    }

    public record AuthorizeUrlResponse(String url) {
    }
}
