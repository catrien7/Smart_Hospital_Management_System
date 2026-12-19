package com.mycompany.smarthospitalmanagmentsystem.strategy.queue;

import java.util.Collection;
import java.util.Queue;

import com.mycompany.smarthospitalmanagmentsystem.domain.queue.QueueEntry;

public interface QueueStrategy {
    Queue<QueueEntry> createQueue(Collection<QueueEntry> entries);
}
