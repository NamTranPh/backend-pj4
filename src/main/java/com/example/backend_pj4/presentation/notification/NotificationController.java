package com.example.backend_pj4.presentation.notification;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import com.example.backend_pj4.common.pagination.PageResult;
import com.example.backend_pj4.common.annotation.AuthResultUser;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RestController;
import org.springdoc.core.annotations.ParameterObject;

import com.example.backend_pj4.application.dto.notification.NotificationResult;
import com.example.backend_pj4.application.port.in.notification.CountUnreadNotificationsUseCase;
import com.example.backend_pj4.application.port.in.notification.ListUserNotificationsQuery;
import com.example.backend_pj4.domain.repository.filter.NotificationFilter;
import com.example.backend_pj4.application.port.in.notification.MarkNotificationReadUseCase;
import com.example.backend_pj4.application.port.in.notification.MarkAllNotificationsReadUseCase;
import com.example.backend_pj4.application.port.in.notification.DeleteMyNotificationUseCase;
import com.example.backend_pj4.infrastructure.security.AppUserDetails;
import com.example.backend_pj4.presentation.notification.request.RequestNotificationDto;
import com.example.backend_pj4.presentation.common.request.PageableFactory;

import com.example.backend_pj4.common.annotation.AuthRequired;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Notifications")
@AuthRequired
@RestController
@RequestMapping("/api/v1/me/notifications")
public class NotificationController {

    private final ListUserNotificationsQuery listUserNotificationsQuery;
    private final MarkNotificationReadUseCase markNotificationReadUseCase;
    private final CountUnreadNotificationsUseCase countUnreadNotificationsUseCase;
    private final MarkAllNotificationsReadUseCase markAllNotificationsReadUseCase;
    private final DeleteMyNotificationUseCase deleteMyNotificationUseCase;

    public NotificationController(
            ListUserNotificationsQuery listUserNotificationsQuery,
            MarkNotificationReadUseCase markNotificationReadUseCase,
            CountUnreadNotificationsUseCase countUnreadNotificationsUseCase,
            MarkAllNotificationsReadUseCase markAllNotificationsReadUseCase,
            DeleteMyNotificationUseCase deleteMyNotificationUseCase
    ) {
        this.listUserNotificationsQuery = listUserNotificationsQuery;
        this.markNotificationReadUseCase = markNotificationReadUseCase;
        this.countUnreadNotificationsUseCase = countUnreadNotificationsUseCase;
        this.markAllNotificationsReadUseCase = markAllNotificationsReadUseCase;
        this.deleteMyNotificationUseCase = deleteMyNotificationUseCase;
    }

    @Operation(summary = "Lấy danh sách thông báo của người dùng hiện tại. Quyền truy cập: Người dùng đã đăng nhập.")
    @GetMapping
    public PageResult<NotificationResult> list(
            @AuthResultUser UserDetails userDetails,
            @ParameterObject @ModelAttribute RequestNotificationDto query
    ) {
        return listUserNotificationsQuery.execute(
                new NotificationFilter(resolveUserId(userDetails), query.search(), query.getIsRead()),
                PageableFactory.create(query,
                        ListUserNotificationsQuery.SORTABLE, ListUserNotificationsQuery.DEFAULT_SORT));
    }

    @Operation(summary = "Đếm số thông báo chưa đọc. Quyền truy cập: Người dùng đã đăng nhập.")
    @GetMapping("/unread-count")
    public Map<String, Long> unreadCount(@AuthResultUser UserDetails userDetails) {
        String userId = resolveUserId(userDetails);
        return Map.of("unreadCount", countUnreadNotificationsUseCase.execute(userId));
    }

    @Operation(summary = "Đánh dấu thông báo đã đọc. Quyền truy cập: Người dùng đã đăng nhập.")
    @PutMapping("/{id}/read")
    public ResponseEntity<Void> markAsRead(
            @PathVariable String id,
            @AuthResultUser UserDetails userDetails
    ) {
        String userId = resolveUserId(userDetails);
        markNotificationReadUseCase.execute(id, userId, true);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Đánh dấu thông báo chưa đọc. Quyền truy cập: Người dùng đã đăng nhập.")
    @PutMapping("/{id}/unread")
    public ResponseEntity<Void> markAsUnread(
            @PathVariable String id,
            @AuthResultUser UserDetails userDetails
    ) {
        markNotificationReadUseCase.execute(id, resolveUserId(userDetails), false);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Đánh dấu tất cả thông báo đã đọc. Quyền truy cập: Người dùng đã đăng nhập.")
    @PutMapping("/read-all")
    public ResponseEntity<Void> markAllAsRead(@AuthResultUser UserDetails userDetails) {
        markAllNotificationsReadUseCase.execute(resolveUserId(userDetails));
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Xóa thông báo của tài khoản hiện tại. Quyền truy cập: Người dùng đã đăng nhập.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id, @AuthResultUser UserDetails userDetails) {
        deleteMyNotificationUseCase.execute(id, resolveUserId(userDetails));
        return ResponseEntity.ok().build();
    }

    /** userId lấy thẳng từ principal — filter đã nạp sẵn, không cần tra lại database. */
    private String resolveUserId(UserDetails userDetails) {
        return AppUserDetails.userIdOf(userDetails);
    }
}
