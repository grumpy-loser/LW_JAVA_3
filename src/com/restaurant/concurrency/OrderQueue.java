package com.restaurant.concurrency;

import com.restaurant.model.Order;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import com.restaurant.app.Main;
/**
 * Thread-safe order queue for the Producer–Consumer pattern.
 * Uses {@link LinkedBlockingQueue} to handle blocking on full/empty states.
 * The {@code closed} flag allows graceful shutdown of consumer threads.
 */
public class OrderQueue {
    private final BlockingQueue<Order> queue;
    private final int capacity;
    private volatile boolean closed = false; // volatile ensures visibility of the flag across threads
    /**
     * Creates a new {@code OrderQueue} with a fixed capacity.
     *
     * @param capacity the maximum number of orders the queue can hold; must be greater than 0.
     * @throws IllegalArgumentException if capacity is less than or equal to 0.
     */
    public OrderQueue(int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException("capacity");
        this.capacity = capacity;
        this.queue = new LinkedBlockingQueue<>(capacity);
    }

    /**
     * Adds an order to the queue. Blocks if the queue is full.
     *
     * @param order the order to add.
     * @throws InterruptedException if the thread is interrupted while waiting.
     * @throws IllegalStateException if the queue has been closed.
     */
    public void put(Order order) throws InterruptedException {
        if (closed) throw new IllegalStateException("queue closed");
        if (Main.DEBUG) System.out.println(Thread.currentThread().getName()
                + " кладёт заказ #" + order.getId()
                + " (size=" + queue.size() + "/" + capacity + ")");
        queue.put(order);
        if (Main.DEBUG) System.out.println(Thread.currentThread().getName()
                + " положил заказ #" + order.getId()
                + " (size=" + queue.size() + "/" + capacity + ")");
    }
    /**
     * Retrieves and removes an order from the queue. Blocks if the queue is empty.
     *
     * @return the next order in the queue (never null).
     * @throws InterruptedException if the thread is interrupted while waiting.
     */
    public Order take() throws InterruptedException {
        return queue.take();
    }

    /**
     * Tries to retrieve and remove an order with a timeout.
     *
     * @param timeoutMs the maximum time to wait, in milliseconds.
     * @return the order if available within the timeout; otherwise, {@code null}.
     * @throws InterruptedException if the thread is interrupted while waiting.
     */
    public Order poll(long timeoutMs) throws InterruptedException {
        return queue.poll(timeoutMs, TimeUnit.MILLISECONDS);
    }

    /**
     * Marks the queue as closed. No new orders will be accepted.
     */
    public void close() {
        closed = true;
        if (Main.DEBUG) System.out.println("очередь закрыта");
    }

    public boolean isClosed() { return closed; }
    public boolean isEmpty()   { return queue.isEmpty(); }
    public int size()          { return queue.size(); }
    public int getCapacity()   { return capacity; }
}