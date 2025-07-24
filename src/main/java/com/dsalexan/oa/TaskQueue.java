package com.dsalexan.oa;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedDeque;

public class TaskQueue {
    public static final Queue<Runnable> SERVER_QUEUE = new ConcurrentLinkedDeque<>();
}
