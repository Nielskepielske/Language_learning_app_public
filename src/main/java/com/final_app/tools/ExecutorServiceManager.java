package com.final_app.tools;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.ArrayList;
import java.util.List;

public class ExecutorServiceManager {

  private final List<ExecutorService> executorServices;
  private static final long DEFAULT_SHUTDOWN_TIMEOUT_SECONDS = 30; // Default timeout for graceful shutdown

  public ExecutorServiceManager() {
    this.executorServices = new ArrayList<>();
  }

  /**
   * Creates and registers a new fixed-size thread pool.
   *
   * @param poolSize The number of threads in the pool.
   * @return The created ExecutorService.
   */
  public ExecutorService createAndRegisterFixedThreadPool(int poolSize) {
    ExecutorService executorService = Executors.newFixedThreadPool(poolSize);
    executorServices.add(executorService);
    return executorService;
  }

  /**
   * Creates and registers a new cached thread pool.
   * 
   * @return The created ExecutorService.
   */
  public ExecutorService createAndRegisterCachedThreadPool() {
    ExecutorService executorService = Executors.newCachedThreadPool();
    executorServices.add(executorService);
    return executorService;
  }

  /**
   * Creates and registers a new single-thread executor.
   * 
   * @return The created ExecutorService.
   */
  public ExecutorService createAndRegisterSingleThreadExecutor() {
    ExecutorService executorService = Executors.newSingleThreadExecutor();
    executorServices.add(executorService);
    return executorService;
  }

  /**
   * Creates and registers a new scheduled thread pool.
   *
   * @param corePoolSize The number of threads in the pool.
   * @return The created ScheduledExecutorService.
   */
  public ExecutorService createAndRegisterScheduledThreadPool(int corePoolSize) {
    ExecutorService executorService = Executors.newScheduledThreadPool(corePoolSize);
    executorServices.add(executorService);
    return executorService;
  }

  /**
   * Registers an existing ExecutorService with the manager.
   * This is useful if you create an ExecutorService outside of this manager
   * but still want it to be shut down gracefully by the manager.
   *
   * @param executorService The ExecutorService to register.
   */
  public void registerExecutorService(ExecutorService executorService) {
    if (executorService != null) {
      executorServices.add(executorService);
    }
  }

  /**
   * Initiates a graceful shutdown of all registered ExecutorServices.
   * It attempts to terminate previously submitted tasks, but does not accept new
   * tasks.
   * Waits for a default timeout for tasks to complete.
   */
  public void shutdownAll() {
    shutdownAll(DEFAULT_SHUTDOWN_TIMEOUT_SECONDS, TimeUnit.SECONDS);
  }

  /**
   * Initiates a graceful shutdown of all registered ExecutorServices.
   * It attempts to terminate previously submitted tasks, but does not accept new
   * tasks.
   *
   * @param timeout The maximum time to wait for tasks to complete.
   * @param unit    The time unit of the timeout argument.
   */
  public void shutdownAll(long timeout, TimeUnit unit) {
    System.out.println("Initiating graceful shutdown for all ExecutorServices...");
    for (ExecutorService executorService : executorServices) {
      if (executorService != null && !executorService.isShutdown()) {
        executorService.shutdown(); // Disable new tasks from being submitted
      }
    }

    // Wait for all tasks to complete execution after shutdown request
    for (ExecutorService executorService : executorServices) {
      if (executorService != null) {
        try {
          if (!executorService.awaitTermination(timeout, unit)) {
            System.err.println("ExecutorService did not terminate gracefully within " + timeout + " " + unit
                + ". Forcing shutdown...");
            executorService.shutdownNow(); // Cancel currently executing tasks
            // Wait a bit longer for tasks in progress to respond to interruption
            if (!executorService.awaitTermination(timeout, unit)) {
              System.err.println(
                  "ExecutorService did not terminate after forced shutdown. Some tasks might still be running.");
            }
          }
        } catch (InterruptedException ie) {
          System.err.println("Shutdown interrupted for an ExecutorService. Forcing shutdown...");
          executorService.shutdownNow(); // (Re-)Cancel currently executing tasks
          Thread.currentThread().interrupt(); // Preserve interrupt status
        }
      }
    }
    System.out.println("All ExecutorServices shutdown process completed.");
  }

  /**
   * Forcibly shuts down all registered ExecutorServices immediately.
   * Attempts to stop all actively executing tasks, halts the processing of
   * waiting tasks,
   * and returns a list of the tasks that were awaiting execution.
   * Use with caution as it can lead to unpredictable application state.
   */
  public void shutdownAllNow() {
    System.out.println("Initiating immediate shutdown (shutdownNow) for all ExecutorServices...");
    for (ExecutorService executorService : executorServices) {
      if (executorService != null && !executorService.isShutdown()) {
        List<Runnable> awaitingTasks = executorService.shutdownNow();
        System.out
            .println("ExecutorService had " + awaitingTasks.size() + " tasks awaiting execution that were cancelled.");
      }
    }
    System.out.println("All ExecutorServices immediate shutdown process completed.");
  }

  public static void main(String[] args) {
    ExecutorServiceManager manager = new ExecutorServiceManager();

    // Create and manage a fixed thread pool
    ExecutorService fixedThreadPool = manager.createAndRegisterFixedThreadPool(5);
    System.out.println("Fixed Thread Pool created.");

    // Submit some tasks to the fixed thread pool
    for (int i = 0; i < 10; i++) {
      final int taskId = i;
      fixedThreadPool.submit(() -> {
        try {
          System.out.println("Task " + taskId + " (Fixed) starting...");
          Thread.sleep(1000 + (long) (Math.random() * 2000)); // Simulate work
          System.out.println("Task " + taskId + " (Fixed) finished.");
        } catch (InterruptedException e) {
          System.out.println("Task " + taskId + " (Fixed) interrupted.");
          Thread.currentThread().interrupt();
        }
      });
    }

    // Create and manage a single thread executor
    ExecutorService singleThreadExecutor = manager.createAndRegisterSingleThreadExecutor();
    System.out.println("Single Thread Executor created.");

    // Submit some tasks to the single thread executor
    singleThreadExecutor.submit(() -> {
      try {
        System.out.println("Task A (Single) starting...");
        Thread.sleep(3000); // Simulate work
        System.out.println("Task A (Single) finished.");
      } catch (InterruptedException e) {
        System.out.println("Task A (Single) interrupted.");
        Thread.currentThread().interrupt();
      }
    });
    singleThreadExecutor.submit(() -> {
      try {
        System.out.println("Task B (Single) starting...");
        Thread.sleep(1500); // Simulate work
        System.out.println("Task B (Single) finished.");
      } catch (InterruptedException e) {
        System.out.println("Task B (Single) interrupted.");
        Thread.currentThread().interrupt();
      }
    });

    // In a real application, you would perform your main logic here.
    // For this example, we'll wait a bit before shutting down.
    try {
      Thread.sleep(5000); // Allow some tasks to start/finish
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }

    // Shut down all managed ExecutorServices gracefully
    manager.shutdownAll(10, TimeUnit.SECONDS);

    System.out.println("\n--- Demonstration of shutdownNow ---");
    ExecutorServiceManager manager2 = new ExecutorServiceManager();
    ExecutorService testPool = manager2.createAndRegisterFixedThreadPool(2);
    for (int i = 0; i < 5; i++) {
      final int taskId = i;
      testPool.submit(() -> {
        try {
          System.out.println("Test Task " + taskId + " starting...");
          Thread.sleep(5000); // Long-running task
          System.out.println("Test Task " + taskId + " finished.");
        } catch (InterruptedException e) {
          System.out.println("Test Task " + taskId + " interrupted.");
          Thread.currentThread().interrupt();
        }
      });
    }

    try {
      Thread.sleep(1000); // Let a few tasks start
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }

    manager2.shutdownAllNow(); // Force immediate shutdown
  }
}
