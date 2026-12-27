package com.example.backend_pj4.application.usecase.streaming;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import com.example.backend_pj4.application.service.PlaybackAccessPolicy;
import com.example.backend_pj4.domain.repository.UserRepository;
import com.example.backend_pj4.domain.repository.MembershipRepository;
import com.example.backend_pj4.domain.model.User;
import com.example.backend_pj4.domain.model.Membership;
import com.example.backend_pj4.common.constants.enums.UserRole;
import com.example.backend_pj4.common.exceptions.CustomException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PlaybackAccessTest {
    final UserRepository users = mock(UserRepository.class);
    final MembershipRepository memberships = mock(MembershipRepository.class);
    final Clock clock = Clock.fixed(Instant.parse("2026-12-13T12:00:00Z"), ZoneOffset.UTC);
    final PlaybackAccessPolicy policy = new PlaybackAccessPolicy(users, memberships, clock);

    @Test void issuedTokenCannotBypassBan() {
        when(users.findById("u")).thenReturn(Optional.of(User.builder().id("u").isBanned(true).build()));
        assertThatThrownBy(() -> policy.check("u", false, false)).isInstanceOf(CustomException.class);
    }
    @Test void expiryIsCheckedEvenWhenJobHasNotRunAndEndDateIsInclusive() {
        when(users.findById("u")).thenReturn(Optional.of(User.builder().id("u").build()));
        when(memberships.findActiveByUserId("u")).thenReturn(Optional.of(Membership.builder()
                .isActive(true).endDate(LocalDate.of(2026, 12, 12)).build()));
        assertThatThrownBy(() -> policy.check("u", true, false)).isInstanceOf(CustomException.class);
        when(memberships.findActiveByUserId("u")).thenReturn(Optional.of(Membership.builder()
                .isActive(true).endDate(LocalDate.of(2026, 12, 13)).build()));
        assertThatCode(() -> policy.check("u", true, false)).doesNotThrowAnyException();
    }
    @Test void onlyCurrentAdminCanUsePreviewWithoutMembership() {
        when(users.findById("u")).thenReturn(Optional.of(User.builder().id("u").role(UserRole.USER).build()));
        assertThatThrownBy(() -> policy.check("u", true, true)).isInstanceOf(CustomException.class);
        when(users.findById("u")).thenReturn(Optional.of(User.builder().id("u").role(UserRole.ADMIN).build()));
        assertThatCode(() -> policy.check("u", true, true)).doesNotThrowAnyException();
    }
}
