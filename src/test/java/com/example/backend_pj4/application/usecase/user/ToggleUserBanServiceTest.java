package com.example.backend_pj4.application.usecase.user;

import static org.mockito.Mockito.*;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;
import org.mockito.ArgumentCaptor;
import com.example.backend_pj4.domain.model.User;
import com.example.backend_pj4.domain.repository.RefreshTokenRepository;
import com.example.backend_pj4.domain.repository.UserRepository;

class ToggleUserBanServiceTest {
    @Test
    void sendsNoticeOnlyOnChangedStateAndRevokesRefreshTokensOnBan() {
        UserRepository users = mock(UserRepository.class);
        RefreshTokenRepository tokens = mock(RefreshTokenRepository.class);
        ApplicationEventPublisher events = mock(ApplicationEventPublisher.class);
        when(users.findById("u1")).thenReturn(Optional.of(User.builder()
                .id("u1").email("viewer@example.com").name("Viewer").isBanned(false).build()));
        var service = new ToggleUserBanService(users, tokens, events);
        service.execute("u1", true);
        service.execute("u1", false);
        verify(tokens).revokeAllByUserId("u1");
        var captured = ArgumentCaptor.forClass(ToggleUserBanService.AccountStatusChanged.class);
        verify(events).publishEvent(captured.capture());
        org.junit.jupiter.api.Assertions.assertTrue(captured.getValue().banned());
    }
}
