package com.ecommerce.notification.service;

import com.ecommerce.common.dto.PageResponse;
import com.ecommerce.common.exception.ResourceNotFoundException;
import com.ecommerce.notification.dto.NotificationDto;
import com.ecommerce.notification.dto.NotificationPreferenceDto;
import com.ecommerce.notification.entity.Notification;
import com.ecommerce.notification.entity.NotificationPreference;
import com.ecommerce.notification.repository.NotificationRepository;
import com.ecommerce.notification.repository.NotificationPreferenceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationPreferenceRepository preferenceRepository;

    public PageResponse<NotificationDto> getUserNotifications(Long userId, int page, int size) {
        Page<Notification> notifications = notificationRepository.findByUserIdOrderByCreatedAtDesc(
                userId, PageRequest.of(page, size));
        List<NotificationDto> dtos = notifications.getContent().stream().map(this::toDto).collect(Collectors.toList());
        return PageResponse.<NotificationDto>builder()
                .content(dtos).page(notifications.getNumber()).size(notifications.getSize())
                .totalElements(notifications.getTotalElements()).totalPages(notifications.getTotalPages())
                .first(notifications.isFirst()).last(notifications.isLast()).build();
    }

    public long getUnreadCount(Long userId) {
        return notificationRepository.countByUserIdAndIsReadFalse(userId);
    }

    @Transactional
    public void markAsRead(Long notificationId, Long userId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification", "id", notificationId));
        if (!notification.getUserId().equals(userId)) {
            throw new ResourceNotFoundException("Notification", "id", notificationId);
        }
        notification.setIsRead(true);
        notificationRepository.save(notification);
    }

    @Transactional
    public void markAllAsRead(Long userId) {
        notificationRepository.markAllAsRead(userId);
    }

    @Transactional
    public Notification createNotification(Long userId, String type, String title, String message, String channel, String referenceId) {
        Notification notification = Notification.builder()
                .userId(userId).type(type).title(title).message(message)
                .channel(channel != null ? channel : "IN_APP")
                .referenceId(referenceId).isRead(false).build();
        return notificationRepository.save(notification);
    }

    public List<NotificationPreferenceDto> getPreferences(Long userId) {
        return preferenceRepository.findByUserId(userId).stream()
                .map(this::toPreferenceDto).collect(Collectors.toList());
    }

    @Transactional
    public NotificationPreferenceDto updatePreference(Long userId, String eventType,
                                                       Boolean emailEnabled, Boolean pushEnabled, Boolean smsEnabled) {
        NotificationPreference pref = preferenceRepository.findByUserIdAndEventType(userId, eventType)
                .orElseGet(() -> {
                    NotificationPreference p = NotificationPreference.builder()
                            .userId(userId).eventType(eventType).build();
                    return preferenceRepository.save(p);
                });
        if (emailEnabled != null) pref.setEmailEnabled(emailEnabled);
        if (pushEnabled != null) pref.setPushEnabled(pushEnabled);
        if (smsEnabled != null) pref.setSmsEnabled(smsEnabled);
        pref = preferenceRepository.save(pref);
        return toPreferenceDto(pref);
    }

    private NotificationDto toDto(Notification n) {
        return NotificationDto.builder().id(n.getId()).userId(n.getUserId())
                .type(n.getType()).title(n.getTitle()).message(n.getMessage())
                .channel(n.getChannel()).isRead(n.getIsRead()).referenceId(n.getReferenceId())
                .createdAt(n.getCreatedAt()).build();
    }

    private NotificationPreferenceDto toPreferenceDto(NotificationPreference p) {
        return NotificationPreferenceDto.builder().id(p.getId()).eventType(p.getEventType())
                .emailEnabled(p.getEmailEnabled()).pushEnabled(p.getPushEnabled())
                .smsEnabled(p.getSmsEnabled()).build();
    }
}