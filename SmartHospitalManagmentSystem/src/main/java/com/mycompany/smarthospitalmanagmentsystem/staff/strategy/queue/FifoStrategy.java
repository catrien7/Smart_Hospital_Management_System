package com.mycompany.smarthospitalmanagmentsystem.staff.strategy.queue;

import com.mycompany.smarthospitalmanagmentsystem.domain.queue.QueueEntry;
import com.mycompany.smarthospitalmanagmentsystem.domain.queue.QueueStatus;


import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Queue;

public class FifoStrategy implements QueueStrategy {

    @Override
    public Queue<QueueEntry> createQueue(Collection<QueueEntry> entries) {

        List<QueueEntry> waitingList = new ArrayList<>();

        for (QueueEntry entry : entries) {
            if (entry.getStatus() == QueueStatus.WAITING) {
                waitingList.add(entry);
            }
        }

        waitingList.sort(Comparator.comparing(QueueEntry::getArrivalTime));

        Queue<QueueEntry> queue = new ArrayDeque<>(waitingList);

        /*
        Queue<QueueEntry> queue = new ArrayDeque<>();
        entries.stream()
            .filter(entry ->
                entry.getStatus() == QueueStatus.WAITING
            )
            .sorted(
                Comparator.comparing(
                    QueueEntry::getArrivalTime
                )
            )
            .forEach(queue::offer);
        */
        return queue;
    }
}
