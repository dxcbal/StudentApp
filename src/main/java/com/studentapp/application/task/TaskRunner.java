package com.studentapp.application.task;

import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

// Пул фоновых потоков приложения.
// Вся работа с БД и файлами выполняется здесь, чтобы окно не зависало,
// а результат возвращается в поток GUI через uiExecutor.
public class TaskRunner {

    private final ExecutorService pool;
    private final Executor uiExecutor;

    public TaskRunner(int threads, Executor uiExecutor) {
        this.uiExecutor = uiExecutor;
        AtomicInteger counter = new AtomicInteger(1); // потокобезопасный счётчик для имён потоков
        this.pool = Executors.newFixedThreadPool(threads, r -> {
            Thread t = new Thread(r, "worker-" + counter.getAndIncrement());
            t.setDaemon(true); // потоки не мешают закрыть приложение
            return t;
        });
    }

    // Запустить Runnable в фоне (LoadTask, ExportTask)
    public void execute(Runnable task) {
        pool.execute(task);
    }

    // Запустить задачу с результатом: onSuccess / onError вызываются уже в потоке GUI
    public <T> void run(Callable<T> job, Consumer<T> onSuccess, Consumer<Exception> onError) {
        pool.submit(() -> {
            try {
                T result = job.call();
                uiExecutor.execute(() -> onSuccess.accept(result));
            } catch (Exception e) {
                uiExecutor.execute(() -> onError.accept(e));
            }
        });
    }

    // Запустить несколько задач одновременно и дождаться всех (Future)
    public <T> List<Future<T>> invokeAll(List<? extends Callable<T>> jobs) throws InterruptedException {
        return pool.invokeAll(jobs);
    }

    public void shutdown() {
        pool.shutdown();
    }
}
