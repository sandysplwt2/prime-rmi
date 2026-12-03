# Part I — Remote Procedure Calls (10 minutes)

## Prerequisites

- JDK 17 or newer and a compatible installed Gradle version (Gradle 8.5+ for JDK 21).
- Two VMs that can communicate over TCP ports 1099 and 1100 on a trusted classroom network.
- Extract this project on both VMs. Run commands from the project directory.
- Check `java -version` and `gradle --version` before class.
- This project uses installed Gradle; a Gradle wrapper is not bundled. No external Java libraries are needed.

## First 3 minutes — Run the service

On the server VM, use `ip addr` to identify its reachable IP address. Replace the example IP below with that address:

```bash
gradle --console=plain runServer -PserverHost=192.168.1.50
```

Wait for `PrimeService server ready`, then leave the server running. The Gradle task remains active because the server waits for incoming RPC requests. Port 1099 is the RMI registry; port 1100 handles remote method calls. The hostname property tells RMI which address to advertise in the stub.

On the client VM:

```bash
gradle --console=plain runClient -PserverHost=192.168.1.50
```

Expected application output:

```text
Connecting to PrimeService on 192.168.1.50
isPrime(97) = true
isPrime(100) = false
```

Expected server output after the client runs:

```text
PrimeService server ready
Received remote request: isPrime(97)
Received remote request: isPrime(100)
```

If hostname resolution works between VMs, use a hostname such as `CS301C1.local` instead of the IP address on both commands.

For a local test, omit `-PserverHost` on both commands and use two terminals.

## Next 5 minutes — Extend the service

1. Add `long countPrimes(long start, long end) throws RemoteException;` to `PrimeService.java`.
2. Implement it in `PrimeServiceImpl.java` using `isPrime()` for each number in the inclusive range. Assume 2 <= start <= end <= 1,000,000,000.
3. Update `Client.java` to invoke the new remote method and print the result for the range 2 through 100.
4. Ensure both VMs have the updated remote interface.

## Improve error handling and verify

Add appropriate try/catch blocks to the client and server, handling lookup and communication failures with meaningful messages. Test the client while the server is stopped. Stop the server with Ctrl+C, restart it using the same command, and rerun the client. Gradle automatically recompiles changed source files. The new call should return 25.

Be prepared to explain why the client needs the remote interface but not the server implementation. Parts II and III start from their own instructor-provided branches.

## Troubleshooting

- Connection refused: verify the server is running and both TCP ports are reachable.
- Lookup works but invocation fails: verify the advertised server IP and port 1100.
- Port already in use: stop the previous server process.
- If Gradle is unavailable, compile with `javac -d out src/main/java/*.java`, then run `java -cp out -Djava.rmi.server.hostname=192.168.1.50 Server` on the server and `java -cp out Client 192.168.1.50` on the client.
