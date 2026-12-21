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
./mvnw spring-boot:run           # prints "Items in storage: 80"
```

Switches (`application.properties` or command line):

- `--storage.logThreadActivity=true` logs every add/remove (decorator `LoggingStorage`)
- `--storage.addDelay=true` waits 15 s before start (time to attach VisualVM) and adds
  busy work and a pause to each iteration, so threads show Running and Sleeping states

Worker threads are named `pool-N-thread-M`. The pool (`ThreadPoolExecutor`) uses
core 2, max 12, keepAlive 5 s and a `SynchronousQueue`, so all 12 tasks run at once.
