package mj.ecom.userservice.service;

import lombok.RequiredArgsConstructor;
import mj.ecom.userservice.common.CommonEcomConstants;
import mj.ecom.userservice.dto.UserRequest;
import mj.ecom.userservice.model.UserRole;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.net.URI;
import java.util.*;

import static mj.ecom.userservice.common.CommonEcomConstants.*;


@Service
@RequiredArgsConstructor
public class KeyCloakAdmin {

    @Value("${keycloak.admin.username}")
    private String adminUsername;

    @Value("${keycloak.admin.password}")
    private String adminPassword;

    @Value("${keycloak.admin.url}")
    private String keyCloakUrl;

    @Value("${keycloak.admin.realm}")
    private String realm;

    @Value("${keycloak.admin.client-id}")
    private String clientId;

    @Value("${keycloak.admin.client-uid}")
    private String clientUid;

    private final RestTemplate restTemplate;

    public String getAdminAccessToken() {
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add(CLIENT_ID, clientId);
        params.add(USERNAME, adminUsername);
        params.add(PASSWORD, adminPassword);
        params.add(GRANT_TYPE, PASSWORD);

        HttpEntity<MultiValueMap<String, String>> entity = httpEntity(params);

        String url = keyCloakUrl + REALMS + realm + "/protocol/openid-connect/token";

        ResponseEntity<Map<String, Object>> response = restTemplate.exchange(url, HttpMethod.POST, entity, new ParameterizedTypeReference<>() {
        });

        return response.getBody() != null ? response.getBody().get(ACCESS_TOKEN).toString() : "Access Token not found!";
    }

    private HttpEntity<MultiValueMap<String, String>> httpEntity(MultiValueMap<String, String> params) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        return new HttpEntity<>(params, headers);
    }

    public String createUser(String token, UserRequest userRequest) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);

        Map<String, Object> userPayload = new HashMap<>();
        userPayload.put(USERNAME, userRequest.getUserName());
        userPayload.put(EMAIL, userRequest.getEmail());
        userPayload.put(ENABLED, true);
        userPayload.put(FIRST_NAME, userRequest.getFirstName());
        userPayload.put(LAST_NAME, userRequest.getLastName());

        Map<String, Object> credentials = new HashMap<>();
        credentials.put(TYPE, PASSWORD);
        credentials.put(VALUE, userRequest.getPassword());
        credentials.put(TEMPORARY, false);

        userPayload.put(CREDENTIALS, List.of(credentials));

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(userPayload, headers);

        String url = keyCloakUrl + ADMIN_REALMS + realm + "/users";

        ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);

        if (!HttpStatus.CREATED.equals(response.getStatusCode())) {
            throw new IllegalStateException("Failed to create user in keycloak" + response.getBody());
        }

        // Extracting keycloak user id from response headers
        URI location = response.getHeaders().getLocation();
        if (location == null) {
            throw new IllegalStateException("Keycloak did not return Location Header" + response.getBody());
        }

        String path = location.getPath();
        return path.substring(path.lastIndexOf("/") + 1);
    }

    private Map<String, Object> getRealmRoleRepresentation(String token, String roleName) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);

        HttpEntity<Void> entity = new HttpEntity<>(headers);
        String url = keyCloakUrl + ADMIN_REALMS + realm + "/clients/" + clientUid + "/roles/" + roleName;
        ResponseEntity<Map<String, Object>> response = restTemplate.exchange(url, HttpMethod.GET, entity, new ParameterizedTypeReference<>() {
        });
        return response.getBody();
    }

    public void assignRealmRoleToUser(String username, UserRole roleName, String userId) {
        String token = getAdminAccessToken();
        Map<String, Object> roleRep = getRealmRoleRepresentation(token, String.valueOf(roleName));

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<List<Map<String, Object>>> entity = new HttpEntity<>(List.of(roleRep), headers);

        String url = keyCloakUrl + ADMIN_REALMS + realm + "/users/" + userId + "/role-mappings/clients/" + clientUid;

        ResponseEntity<Void> response = restTemplate.postForEntity(url, entity, Void.class);

        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new IllegalArgumentException(" Failed to assign role" + roleName + " to user " + username + ": HTTP " + response.getStatusCode() + " " + response.getBody());
        }
    }

    public String getUserAccessToken(String username, String password) {
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("client_id", clientId);
        params.add("grant_type", "password");
        params.add("username", username);
        params.add("password", password);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        HttpEntity<MultiValueMap<String, String>> entity = new HttpEntity<>(params, headers);

        String url = keyCloakUrl + REALMS + realm + "/protocol/openid-connect/token";

        ResponseEntity<Map<String, Object>> response = restTemplate.exchange(url, HttpMethod.POST, entity, new ParameterizedTypeReference<>() {
        });

        if (!Objects.requireNonNull(response.getBody()).containsKey("access_token")) {
            throw new IllegalArgumentException(" Failed to obtain user access token from keycloak ");
        }
        return response.getBody().get(ACCESS_TOKEN).toString();
    }
}

