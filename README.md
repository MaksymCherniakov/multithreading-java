## Profiling results (VisualVM)

### Threads
![Threads timeline](docs/profiling/threads.png)

### CPU and heap
![Monitor](docs/profiling/monitor.png)

## Running

```
./mvnw test                      # 15 repeated runs, storage must end with 80 items
./mvnw spring-boot:run           # prints "Items in storage: 80"
```

Switches (`application.properties` or command line):

- `--storage.logThreadActivity=true` logs every add/remove (decorator `LoggingStorage`)
- `--storage.addDelay=true` waits 15 s before start (time to attach VisualVM) and adds
  busy work and a pause to each iteration, so threads show Running and Sleeping states

Worker threads are named `pool-1-thread-N`. The pool (`ThreadPoolExecutor`) uses
core 2, max 12, keepAlive 5 s and a `SynchronousQueue`, so all 12 tasks run at once.
