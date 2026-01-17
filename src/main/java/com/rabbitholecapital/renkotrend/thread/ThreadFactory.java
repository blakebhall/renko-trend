package com.rabbitholecapital.renkotrend.thread;

import org.springframework.stereotype.Service;

@Service
public class ThreadFactory {

    public Thread createThread(Worker worker) {
        Thread thread = new Thread(worker, worker.getName());
        thread.setPriority(worker.getPriority());
        return thread;
    }
}
