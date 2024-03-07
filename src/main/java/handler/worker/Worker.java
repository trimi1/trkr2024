package handler.worker;

import handler.task.Task;

import java.net.Socket;
import java.util.concurrent.BlockingDeque;

public class Worker implements Runnable {
    private final BlockingDeque<Task> tasks;

    public Worker(BlockingDeque<Task> tasks) {
        this.tasks = tasks;
    }

    @Override
    public void run() {
        while (true) {
            try {
                Task task = tasks.take();
                task.execute();
            } catch (InterruptedException e) {
                System.out.println(e.getMessage());
            }
        }
    }
}
