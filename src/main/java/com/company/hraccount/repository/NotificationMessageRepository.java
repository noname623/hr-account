package com.company.hraccount.repository;

import com.company.hraccount.entity.notification.NotificationMessage;
import io.jmix.core.FetchPlan;
import io.jmix.core.repository.ApplyConstraints;
import io.jmix.core.repository.JmixDataRepository;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ApplyConstraints(false)
public interface NotificationMessageRepository extends JmixDataRepository<NotificationMessage, UUID> {
    boolean existsByRecipient_IdAndSourceIdAndEventTypeAndEventDate(
            UUID recipientId, UUID sourceId, String eventType, LocalDate eventDate);

    List<NotificationMessage> findByRecipient_UsernameOrderByCreatedAtDesc(String username, Pageable pageable);

    List<NotificationMessage> findByEmailAddressIsNotNullAndEmailMessageIdIsNullOrderByCreatedAtAsc(Pageable pageable);

    Optional<NotificationMessage> findByIdAndRecipient_Username(UUID id, String username);

    default Optional<NotificationMessage> findByIdForUpdate(UUID id) {
        return getDataManager().unconstrained().load(NotificationMessage.class).id(id)
                .fetchPlan(FetchPlan.LOCAL).lockMode(LockModeType.PESSIMISTIC_WRITE).optional();
    }
}
