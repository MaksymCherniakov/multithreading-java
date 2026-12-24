## Task 6.4 (stock market simulation)

Package `org.example.multithreading.stockmarket`, no `synchronized`. Several `Broker`s (one pool
thread each) buy and sell `Stock`s on a `StockMarket`; a `MarketEvents` thread adds random crises
(all prices x0.7-0.9) and positive news (one price x1.05-1.15).

- `Stock`: price and shares on offer behind a `ReentrantLock`; a purchase raises the price, a sale lowers it.
- `StockMarket`: index = average price, recalculated after every trade and event
  (`updateIndex()` under a lock). When it falls 20% below its start value (`isMarketCrashed()`)
  trading is suspended (`AtomicBoolean`) and brokers stop. The pool is stopped when all brokers are done.
- `Broker`: random number of transactions within a time period; strategy (aggressive / conservative),
  balance, portfolio and trade history. A `CountDownLatch` starts everyone at once, another one
  signals that all brokers are done.
- Every trade, price change, event and index update is logged.

```
./mvnw spring-boot:run -Dspring-boot.run.arguments=--app.task=stockmarket
```

Switches (`application.properties` or command line):

- `--market.virtualThreads=true` runs brokers on virtual threads instead of a fixed `ThreadPoolExecutor`
  (threads are named `market-N`)
- `--market.addDelay=true` waits 15 s before start (time to attach VisualVM) and makes the run longer (60 s)
- `--market.crisisChance=0` turns crises off (default 0.2 per event), useful for a long profiling run

VisualVM screenshots for this task are not added yet (`docs/profiling/task_6_4/`). Note that the
Threads tab does not list virtual threads, so profile with the default platform threads.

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
