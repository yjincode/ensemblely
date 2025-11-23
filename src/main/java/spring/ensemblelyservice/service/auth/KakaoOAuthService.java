package spring.ensemblelyservice.service.auth;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import spring.ensemblelyservice.config.auth.OAuth2Properties;
import spring.ensemblelyservice.dto.auth.KakaoUserInfo;

/**
 * 카카오 OAuth 검증 서비스
 * - Authorization Code를 Access Token으로 교환
 * - 사용자 정보 조회
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class KakaoOAuthService {

    private final OAuth2Properties oAuth2Properties;
    private final RestTemplate restTemplate = new RestTemplate();

    private static final String KAKAO_TOKEN_URL = "https://kauth.kakao.com/oauth/token";
    private static final String KAKAO_USER_INFO_URL = "https://kapi.kakao.com/v2/user/me";

    /**
     * Authorization Code를 Access Token으로 교환 후 사용자 정보 조회
     *
     * @param code 프론트엔드에서 받은 Authorization Code
     * @param redirectUri 카카오에 등록된 Redirect URI
     * @return 카카오 사용자 정보 (검증 실패 시 null)
     */
    public KakaoUserInfo exchangeCodeForUserInfo(String code, String redirectUri) {
        try {
            // 1. Authorization Code → Access Token 교환
            String accessToken = getAccessToken(code, redirectUri);
            if (accessToken == null) {
                log.warn("카카오 액세스 토큰 발급 실패");
                return null;
            }

            // 2. Access Token으로 사용자 정보 조회
            return getUserInfo(accessToken);

        } catch (Exception e) {
            log.error("카카오 OAuth 처리 중 예상치 못한 오류 발생", e);
            return null;
        }
    }

    /**
     * Authorization Code를 Access Token으로 교환
     */
    private String getAccessToken(String code, String redirectUri) {
        try {
            String clientId = oAuth2Properties.getKakao().getClientId();
            log.info("카카오 토큰 교환 시도: clientId={}, redirectUri={}, code={}",
                    clientId != null ? clientId.substring(0, Math.min(10, clientId.length())) + "..." : "null",
                    redirectUri,
                    code != null ? "존재" : "null");

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
            params.add("grant_type", "authorization_code");
            params.add("client_id", clientId);
            params.add("redirect_uri", redirectUri);
            params.add("code", code);

            HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(params, headers);

            ResponseEntity<JsonNode> response = restTemplate.exchange(
                    KAKAO_TOKEN_URL,
                    HttpMethod.POST,
                    request,
                    JsonNode.class
            );

            JsonNode body = response.getBody();
            if (body != null && body.has("access_token")) {
                String accessToken = body.get("access_token").asText();
                log.info("카카오 액세스 토큰 발급 성공");
                return accessToken;
            }

            return null;

        } catch (HttpClientErrorException e) {
            log.warn("카카오 토큰 교환 오류: status={}, body={}",
                    e.getStatusCode(), e.getResponseBodyAsString());
            return null;
        } catch (Exception e) {
            log.error("카카오 토큰 교환 중 예상치 못한 오류 발생", e);
            return null;
        }
    }

    /**
     * Access Token으로 사용자 정보 조회
     */
    private KakaoUserInfo getUserInfo(String accessToken) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.add("Authorization", "Bearer " + accessToken);
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            ResponseEntity<KakaoUserInfo> response = restTemplate.exchange(
                    KAKAO_USER_INFO_URL,
                    HttpMethod.GET,
                    new HttpEntity<>(headers),
                    KakaoUserInfo.class
            );

            KakaoUserInfo userInfo = response.getBody();

            if (userInfo != null && userInfo.isSuccess()) {
                return userInfo;
            } else {
                log.warn("카카오 사용자 정보 조회 실패: id={}, kakaoAccount={}",
                        userInfo != null ? userInfo.getId() : "null",
                        userInfo != null && userInfo.getKakaoAccount() != null ? "존재" : "null");
                return null;
            }

        } catch (HttpClientErrorException e) {
            log.warn("카카오 사용자 정보 조회 오류: status={}, body={}",
                    e.getStatusCode(), e.getResponseBodyAsString());
            return null;
        } catch (Exception e) {
            log.error("카카오 사용자 정보 조회 중 예상치 못한 오류 발생", e);
            return null;
        }
    }
}
