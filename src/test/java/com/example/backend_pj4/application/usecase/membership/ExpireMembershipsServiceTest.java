package com.example.backend_pj4.application.usecase.membership;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import com.example.backend_pj4.domain.repository.MembershipRepository;

class ExpireMembershipsServiceTest {
    @Test
    void expiresOnlyMembershipsEndedBeforeToday() {
        MembershipRepository repository = mock(MembershipRepository.class);
        LocalDate today = LocalDate.of(2026, 12, 14);
        when(repository.expireEndedMemberships(today)).thenReturn(2);

        assertEquals(2, new ExpireMembershipsService(repository).execute(today));
        verify(repository).expireEndedMemberships(today);
    }
}
