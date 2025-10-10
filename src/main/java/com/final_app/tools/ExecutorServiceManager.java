package com.final_app.tools;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ScheduledExecutorService; // Added for clarity with ScheduledThreadPool

public class ExecutorServiceManager {

  // 1. Private static instance of the class
  private static ExecutorServiceManager instance;

  // 2. Private constructor to prevent direct instantiation
  private ExecutorServiceManager() {
    this.executorServices = new ArrayList<>();
    // Optional: Register a shutdown hook immediately when the singleton is created
    Runtime.getRuntime().addShutdownHook(new Thread(() -> {
      System.out.println(
          "\nApplication shutdown hook activated (from Singleton Manager). Initiating graceful shutdown of all ExecutorServices.");
      shutdownAll(20, TimeUnit.SECONDS); // Give it a generous timeout
      System.out.println("All ExecutorServices handled by shutdown hook (from Singleton Manager).");
    }));
  }

  // 3. Public static method to get the instance
  public static synchronized ExecutorServiceManager getInstance() {
    if (instance == null) {
      instance = new ExecutorServiceManager();
    }
    return instance;
  }

  private final List<ExecutorService> executorServices;
  private static final long DEFAULT_SHUTDOWN_TIMEOUT_SECONDS = 30;

  /**
   * Creates and registers a new fixed-size thread pool.
   *
   * @param poolSize The number of threads in the pool.
   * @param name     Optional name for the pool, useful for debugging.
   * @return The created ExecutorService.
   */
  public ExecutorService createAndRegisterFixedThreadPool(int poolSize) {
    // Consider using ThreadFactory for better naming and diagnostics
    ExecutorService executorService = Executors.newFixedThreadPool(poolSize,
        r -> new Thread(r,
            "FixedThreadPool-" + poolSize + "-" + Thread.currentThread().getName() + "-" + System.nanoTime()));
    executorServices.add(executorService);
    System.out.println("Registered FixedThreadPool with size " + poolSize);
    return executorService;
  }

  /**
   * Creates and registers a new cached thread pool.
   * 
   * @return The created ExecutorService.
   */
  public ExecutorService createAndRegisterCachedThreadPool() {
    ExecutorService executorService = Executors.newCachedThreadPool(
        r -> new Thread(r, "CachedThreadPool-" + Thread.currentThread().getName() + "-" + System.nanoTime()));
    executorServices.add(executorService);
    System.out.println("Registered CachedThreadPool.");
    return executorService;
  }

  /**
   * Creates and registers a new single-thread executor.
   * 
   * @return The created ExecutorService.
   */
  public ExecutorService createAndRegisterSingleThreadExecutor() {
    ExecutorService executorService = Executors.newSingleThreadExecutor(
        r -> new Thread(r, "SingleThreadExecutor-" + Thread.currentThread().getName() + "-" + System.nanoTime()));
    executorServices.add(executorService);
    System.out.println("Registered SingleThreadExecutor.");
    return executorService;
  }

  /**
   * Creates and registers a new scheduled thread pool.
   *
   * @param corePoolSize The number of threads in the pool.
   * @return The created ScheduledExecutorService.
   */
  public ScheduledExecutorService createAndRegisterScheduledThreadPool(int corePoolSize) {
    ScheduledExecutorService executorService = Executors.newScheduledThreadPool(corePoolSize,
        r -> new Thread(r,
            "ScheduledThreadPool-" + corePoolSize + "-" + Thread.currentThread().getName() + "-" + System.nanoTime()));
    executorServices.add(executorService);
    System.out.println("Registered ScheduledThreadPool with size " + corePoolSize);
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
      System.out.println("Registered external ExecutorService.");
    }
  }

  public void shutdownAll() {
    shutdownAll(DEFAULT_SHUTDOWN_TIMEOUT_SECONDS, TimeUnit.SECONDS);
  }

  public void shutdownAll(long timeout, TimeUnit unit) {
    System.out.println("Initiating graceful shutdown for all " + executorServices.size() + " ExecutorServices...");
    // Step 1: Request shutdown for all services
    for (ExecutorService executorService : executorServices) {
      if (executorService != null && !executorService.isShutdown()) {
        executorService.shutdown();
      }
    }

    // Step 2: Wait for termination of each service
    for (ExecutorService executorService : executorServices) {
      if (executorService != null) {
        try {
          if (!executorService.awaitTermination(timeout, unit)) {
            System.err.println("ExecutorService did not terminate gracefully within " + timeout + " " + unit
                + ". Forcing shutdown...");
            executorService.shutdownNow(); // Attempt to interrupt actively running tasks
            // Wait a bit longer for tasks in progress to respond to interruption
            if (!executorService.awaitTermination(timeout, unit)) {
              System.err.println(
                  "ExecutorService did not terminate after forced shutdown. Some tasks might still be running.");
            }
          }
        } catch (InterruptedException ie) {
          System.err.println("Shutdown interrupted for an ExecutorService. Forcing shutdown...");
          executorService.shutdownNow();
          Thread.currentThread().interrupt(); // Preserve interrupt status
        }
      }
    }
    System.out.println("All ExecutorServices shutdown process completed.");
  }

  public void shutdownAllNow() {
    System.out.println(
        "Initiating immediate shutdown (shutdownNow) for all " + executorServices.size() + " ExecutorServices...");
    for (ExecutorService executorService : executorServices) {
      if (executorService != null && !executorService.isShutdown()) {
        List<Runnable> awaitingTasks = executorService.shutdownNow();
        System.out
            .println("ExecutorService had " + awaitingTasks.size() + " tasks awaiting execution that were cancelled.");
      }
    }
    System.out.println("All ExecutorServices immediate shutdown process completed.");
  }
}
