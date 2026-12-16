package greencity.aspects;

import greencity.annotations.ValidCurrentUserId;
import greencity.client.RestClient;
import greencity.constant.ErrorMessage;
import greencity.dto.user.UserVO;
import greencity.exception.exceptions.NotCurrentUserException;
import java.lang.reflect.Method;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CurrentUserIdValidationAspectTest {
    private static final String EMAIL = "taras@gmail.com";

    @Mock
    private RestClient restClient;
    @Mock
    private JoinPoint joinPoint;
    @Mock
    private MethodSignature signature;

    @InjectMocks
    private CurrentUserIdValidationAspect aspect;

    /**
     * Test double that imitates a controller with different parameter layouts.
     */
    static class FakeController {
        public void annotated(@ValidCurrentUserId Long userId) {
            // test double
        }

        public void annotatedSecond(String text, @ValidCurrentUserId Long userId) {
            // test double
        }

        public void notAnnotated(Long userId) {
            // test double
        }
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    private void mockJoinPoint(String methodName, Class<?>[] parameterTypes, Object[] args)
        throws NoSuchMethodException {
        Method method = FakeController.class.getMethod(methodName, parameterTypes);
        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.getMethod()).thenReturn(method);
        when(joinPoint.getTarget()).thenReturn(new FakeController());
        when(joinPoint.getArgs()).thenReturn(args);
    }

    private void authenticate() {
        SecurityContextHolder.getContext()
            .setAuthentication(new UsernamePasswordAuthenticationToken(EMAIL, null));
    }

    @Test
    void validateCurrentUserIdParameterPassesForOwnIdTest() throws NoSuchMethodException {
        mockJoinPoint("annotated", new Class<?>[] {Long.class}, new Object[] {1L});
        authenticate();
        when(restClient.findByEmail(EMAIL)).thenReturn(UserVO.builder().id(1L).email(EMAIL).build());

        assertDoesNotThrow(() -> aspect.validateCurrentUserIdParameter(joinPoint));
        verify(restClient).findByEmail(EMAIL);
    }

    @Test
    void validateCurrentUserIdParameterThrowsForForeignIdTest() throws NoSuchMethodException {
        mockJoinPoint("annotated", new Class<?>[] {Long.class}, new Object[] {2L});
        authenticate();
        when(restClient.findByEmail(EMAIL)).thenReturn(UserVO.builder().id(1L).email(EMAIL).build());

        NotCurrentUserException exception = assertThrows(NotCurrentUserException.class,
            () -> aspect.validateCurrentUserIdParameter(joinPoint));
        assertEquals(ErrorMessage.NOT_A_CURRENT_USER, exception.getMessage());
    }

    @Test
    void validateCurrentUserIdParameterFindsAnnotatedParameterAtAnyPositionTest() throws NoSuchMethodException {
        mockJoinPoint("annotatedSecond", new Class<?>[] {String.class, Long.class}, new Object[] {"text", 5L});
        authenticate();
        when(restClient.findByEmail(EMAIL)).thenReturn(UserVO.builder().id(7L).email(EMAIL).build());

        assertThrows(NotCurrentUserException.class, () -> aspect.validateCurrentUserIdParameter(joinPoint));
    }

    @Test
    void validateCurrentUserIdParameterSkipsMethodsWithoutAnnotationTest() throws NoSuchMethodException {
        Method method = FakeController.class.getMethod("notAnnotated", Long.class);
        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.getMethod()).thenReturn(method);
        when(joinPoint.getTarget()).thenReturn(new FakeController());

        assertDoesNotThrow(() -> aspect.validateCurrentUserIdParameter(joinPoint));
        verify(restClient, never()).findByEmail(anyString());
    }
}
