package spring.ensemblelyservice.config.auth;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 현재 인증된 사용자의 ID를 주입받는 어노테이션
 *
 * 사용 예시:
 * <pre>
 * {@code
 * @GetMapping("/me/profile")
 * public ResponseEntity<?> getProfile(@CurrentUserId Long userId) {
 *     // userId 사용
 * }
 * }
 * </pre>
 */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
public @interface CurrentUserId {
}
