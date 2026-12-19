package com.mycompany.smarthospitalmanagmentsystem.staff.strategy.queue;

import com.mycompany.smarthospitalmanagmentsystem.domain.queue.QueueEntry;
import com.mycompany.smarthospitalmanagmentsystem.domain.queue.QueueStatus;

import java.util.Collection;
import java.util.Comparator;
import java.util.PriorityQueue;
import java.util.Queue;

public class PriorityStrategy implements QueueStrategy {

    @Override
    public Queue<QueueEntry> createQueue(
            Collection<QueueEntry> entries) {

        Comparator<QueueEntry> comparator =
            Comparator
                .comparingInt((QueueEntry entry) -> entry.getPriority().getLevel())
                .thenComparing(QueueEntry::getArrivalTime);

        Queue<QueueEntry> queue = new PriorityQueue<>(comparator);

        entries.stream()
            .filter(entry -> entry.getStatus() == QueueStatus.WAITING)
            .forEach(queue::offer);

        return queue;
    }
}
