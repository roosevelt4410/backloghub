package co.com.bancoomeva.backlog.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import co.com.bancoomeva.backlog.dto.auth.ExternalProfileAuthRequest;
import co.com.bancoomeva.backlog.dto.auth.ExternalProfileAuthResponse;

@Service
public class ExternalProfileAuthService {

    private final RestClient restClient;

    public ExternalProfileAuthService(
            @Value("${api.url.profile}") String externalAuthUrl
    ) {

        this.restClient = RestClient.builder()
                .baseUrl(externalAuthUrl)
                .build();
    }

    public ExternalProfileAuthResponse validarUsuario(
            ExternalProfileAuthRequest request
    ) {

        return restClient
                .post()
                .body(request)
                .retrieve()
                .body(ExternalProfileAuthResponse.class);
    }
}