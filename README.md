# Part II — Debugging Distributed Applications

## Requirements
Java 17 or newer, installed Gradle, and VS Code with Extension Pack for Java. Use matching PartII source on both VMs. Open the directory containing build.gradle in VS Code.

## Security warning
JDWP has no built-in authentication or encryption. Enable it only on disposable classroom VMs with no sensitive data, passwords, GitHub tokens, SSH private keys, or sensitive shared host folders. Assume accessible data could become public. Restrict network access to authorized machines whenever practical; do not expose JDWP to the internet. A compromised VM can also threaten other network machines. Disable debugging when finished. No SSH setup is required.

## Start the server
On the server VM, check out PartII and run (replace myvm2.local with its reachable hostname or IP):

```bash
gradle --console=plain runServer -PserverHost=myvm2.local -PdebugServer
```

Keep the terminal running. Ports 1099 (registry), 1100 (remote methods), and 5005 (debugger) must be reachable from the authorized client VM. The debugger is optional and disabled without -PdebugServer.

## Start the client and debug
On the client VM, check out PartII and open the project in VS Code. Edit both occurrences of myvm2.local in .vscode/launch.json to match the server. Wait for Java project import to finish.

1. Select **Debug Remote Server** in Run and Debug and start it.
2. Set server breakpoints on the assignment and following logging statement in countPrimes(PrimeRequest request).
3. Set client breakpoints on the RPC and following output statement.
4. Select **Debug Local Client** and start a second debugging session. Switch sessions using the CALL STACK pane.
5. Inspect the request before the RPC, step over the server assignment, inspect the result, then resume the server and inspect the client result.
6. Explain the discrepancy, implement a fix, rebuild both copies and restart the server. Verify Result: 25.

To reproduce without a debugger:

```bash
gradle --console=plain runClient -PserverHost=myvm2.local
```

The starter intentionally reports Result: -1 even though the server calculates 25. The solution is not included.

## Logging and cleanup
Server logging is configured by logging.properties; FINE messages for PrimeServiceImpl are enabled. Console logging is for classroom simplicity. Stop the server with Ctrl+C when finished. To run without the debug listener, restart without -PdebugServer.

The next exercise starts from the instructor's PartIII branch.
