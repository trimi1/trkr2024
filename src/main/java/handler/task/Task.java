package handler.task;

import java.util.concurrent.locks.Lock;

public interface Task {
    void execute(Lock lock);
}
