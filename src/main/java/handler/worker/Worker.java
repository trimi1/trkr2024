package handler.worker;

import handler.task.Task;

import java.net.Socket;
import java.util.concurrent.BlockingDeque;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class Worker implements Runnable {
    private final BlockingQueue<Task> tasks;
    private final Lock lock = new ReentrantLock();

    public Worker(BlockingQueue<Task> tasks) {
        this.tasks = tasks;
    }

    @Override
    public void run() {
        while (true) {
            try {
                Task task = this.tasks.take();
                System.out.println(task);
                task.execute(this.lock);
            } catch (InterruptedException e) {
                System.out.println(e.getMessage());
            }
        }
    }
}
