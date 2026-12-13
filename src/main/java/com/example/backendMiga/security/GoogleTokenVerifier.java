package com.example.backendMiga.security;


import com.example.backendMiga.exception.ReglaNegocioException;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class GoogleTokenVerifier {

    private final String clientId;
    private final GoogleIdTokenVerifier verifier;

    public GoogleTokenVerifier(@Value("${app.google.client-id:}") String clientId) {
        this.clientId = clientId == null ? "" : clientId.trim();
        this.verifier = new GoogleIdTokenVerifier.Builder(new NetHttpTransport(), GsonFactory.getDefaultInstance())
                .setAudience(this.clientId.isEmpty() ? List.of() : List.of(this.clientId))
                .build();
    }

    public GoogleIdToken.Payload verificar(String idToken) {
        if (clientId.isEmpty()) {
            throw new ReglaNegocioException("Falta configurar GOOGLE_CLIENT_ID en el servidor");
        }
        GoogleIdToken token;
        try {
            token = verifier.verify(idToken);
        } catch (Exception e) {
            throw new ReglaNegocioException("No pudimos validar tu cuenta de Google. Inténtalo de nuevo.");
        }
        if (token == null) throw new ReglaNegocioException("El token de Google no es válido o ya venció");
        GoogleIdToken.Payload p = token.getPayload();
        if (!Boolean.TRUE.equals(p.getEmailVerified()))
            throw new ReglaNegocioException("Tu correo de Google no está verificado");
        return p;
    }
}