# Part III — Fault Tolerance and Recovery

Use JDK 17+ and installed compatible Gradle. Check out PartIII on both VMs. No external libraries are needed. Use disposable VMs on a restricted network; allow TCP 1099 and 1100 between them. No JDWP is needed.

## Start and verify

On server VM (replace myvm2.local with your actual server hostname or IP):

```bash
gradle --console=plain runWatchdog -PserverHost=myvm2.local
```

On client VM:

```bash
gradle --console=plain runClient -PserverHost=myvm2.local
```

The watchdog launches the server and reports its PID. The client repeatedly prints `countPrimes(2, 100) = 25`. The starter intentionally does not recover automatically yet. Stop both tasks with Ctrl+C before rebuilding. For a manual server-only demonstration use runServer instead of runWatchdog, never both at once.

## Complete the exercise (15 minutes)

1. Complete Client.countWithRecovery: at most three attempts per polling cycle, catch RemoteException and NotBoundException, invalidate the cached stub, delay between attempts, and look up a new stub. Preserve the final exception as the cause if retries fail.
2. Complete Watchdog.checkAndRecover: restart a terminated child after a delay; count consecutive failed health checks (threshold two), reset on success, force termination of a hung child and confirm exit with a bounded wait before restarting. Allow startup grace after each restart and avoid tight restart loops. The socket factory, ping, process launching and scheduler are supplied.
3. Rebuild and run both tasks. Verify normal operation. On your own server VM, identify the child PID from watchdog logs (or `jps -l`). Run `kill -9 <server-pid>` and verify a new PID and successful client requests. Then run `kill -STOP <new-server-pid>` and verify recovery from a hang. Replace placeholders with actual numeric PIDs. Never target Gradle or the watchdog. If testing before implementing recovery, `kill -CONT <server-pid>` resumes a suspended child.
4. Record old/new PIDs and relevant logs; neither client nor watchdog should require manual restart.

Socket connection/read timeouts are not end-to-end deadlines. The short prime calculation is safe to retry. The watchdog's health check only verifies the ping RPC path.

## Without Gradle

```bash
javac -g -d out src/main/java/*.java
java -cp out -Djava.util.logging.config.file=logging.properties Watchdog myvm2.local
# In another terminal or on the client VM (compile there too):
java -cp out Client myvm2.local
```
