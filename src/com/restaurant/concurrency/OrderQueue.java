package com.restaurant.concurrency;

import com.restaurant.model.Order;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;


public class OrderQueue {
    private final BlockingQueue<Order> queue;
    private final int capacity;
    private volatile boolean closed = false;

    public OrderQueue(int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException("capacity");
        this.capacity = capacity;
        this.queue = new LinkedBlockingQueue<>(capacity);
    }

    public void put(Order order) throws InterruptedException {
        if (closed) throw new IllegalStateException("queue closed");
        queue.put(order); // блокируем, если очередь заполнена
    }

    public Order take() throws InterruptedException {
        return queue.take();
    }

    public Order poll(long timeoutMs) throws InterruptedException {
        return queue.poll(timeoutMs, TimeUnit.MILLISECONDS);
    }

    public void close() {
        closed = true;
    }

    public boolean isClosed() { return closed; }
    public boolean isEmpty()   { return queue.isEmpty(); }
    public int size()          { return queue.size(); }
    public int getCapacity()   { return capacity; }
}
