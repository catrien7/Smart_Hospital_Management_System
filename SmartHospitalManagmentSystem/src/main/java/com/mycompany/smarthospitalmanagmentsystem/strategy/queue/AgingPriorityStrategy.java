package com.mycompany.smarthospitalmanagmentsystem.strategy.queue;

import com.mycompany.smarthospitalmanagmentsystem.staff.strategy.queue.*;
import com.mycompany.smarthospitalmanagmentsystem.domain.queue.QueueEntry;
import com.mycompany.smarthospitalmanagmentsystem.domain.queue.QueueStatus;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Comparator;
import java.util.PriorityQueue;
import java.util.Queue;

public class AgingPriorityStrategy implements QueueStrategy {

    private static final long AGING_INTERVAL_MINUTES = 15;

    @Override
    public Queue<QueueEntry> createQueue(
            Collection<QueueEntry> entries) {

        Comparator<QueueEntry> comparator =
            Comparator
                //.comparingInt(this::getEffectivePriority)
                .comparingInt((QueueEntry entry) -> getEffectivePriority(entry))
                .thenComparing(QueueEntry::getArrivalTime);

        Queue<QueueEntry> queue =
            new PriorityQueue<>(comparator);

        for (QueueEntry entry : entries) {

            if (entry.getStatus() == QueueStatus.WAITING) {
                queue.offer(entry);
            }
        }

        return queue;
    }

    private int getEffectivePriority(QueueEntry entry) {

        long waitingMinutes = Duration.between(
            entry.getArrivalTime(),
            LocalDateTime.now()
        ).toMinutes();

        int agingBonus = (int) (
            waitingMinutes / AGING_INTERVAL_MINUTES
        );

        return Math.max(
            1,
            entry.getPriority().getLevel() - agingBonus
        );
    }
}