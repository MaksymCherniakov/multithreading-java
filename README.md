## Task 6.3 (ExecutorService, Future with timeout)

Package `org.example.multithreading.futures`. A `ThreadPoolExecutor` with 4 threads runs
5 `ComputationTask`s; each sleeps a random 1-6 s and returns `taskId * 10`. The main thread
waits for each `Future` with `get(3, SECONDS)` and cancels it with `cancel(true)` on
`TimeoutException`. After each task it logs `active` (`getActiveCount()`), `completed`
(`getCompletedTaskCount()`) and `canceled` (counted manually).

```
./mvnw spring-boot:run           # prints e.g. "Results: {2=20, 3=30, 4=40, 5=50}, canceled: 1"
```

The 3 s timeout starts when `get()` is called, not when the task starts. Futures are
waited for one after another, so later tasks keep running while earlier ones are awaited
and a 5-6 s task can still finish in time. Task 5 starts only when one of the 4 threads
is free.

## Profiling results (VisualVM)

### Task 6.2 (ThreadPoolExecutor, ReadWriteLock)

Run with `--storage.addDelay=true`. The 12 pool threads (`pool-N-thread-M`) start together
after the start signal: live threads grow from 18 to 30 and stay there while the tasks run.

![Threads timeline](docs/profiling/task_6_2/threads.png)

![Monitor](docs/profiling/task_6_2/monitor.png)

Thread dump: [threaddump](docs/profiling/task_6_2/threaddump-1797882039477.tdump)

### Task 6.1 (synchronized, raw threads)

![Threads timeline](docs/profiling/task_6_1/threads.png)

![Monitor](docs/profiling/task_6_1/monitor.png)

## Running

```
./mvnw test                      # 15 repeated runs, storage must end with 80 items
./mvnw spring-boot:run -Dspring-boot.run.arguments=--app.task=storage   # prints "Items in storage: 80"
```

Switches (`application.properties` or command line):

- `--app.task=futures|storage` selects the task to run (default `futures`)

- `--storage.logThreadActivity=true` logs every add/remove (decorator `LoggingStorage`)
- `--storage.addDelay=true` waits 15 s before start (time to attach VisualVM) and adds
  busy work and a pause to each iteration, so threads show Running and Sleeping states

Worker threads are named `pool-N-thread-M`. The pool (`ThreadPoolExecutor`) uses
core 2, max 12, keepAlive 5 s and a `SynchronousQueue`, so all 12 tasks run at once.
