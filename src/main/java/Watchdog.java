import java.io.IOException;
import java.nio.file.Path;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Watchdog {
    private static final Logger logger = Logger.getLogger(Watchdog.class.getName());
    private final String host;
    private Process server;
    private int consecutiveFailures;
    private static final int FAILURE_THRESHOLD = 2;
    private final ScheduledExecutorService monitor = Executors.newSingleThreadScheduledExecutor();

    public Watchdog(String host) { this.host = host; }

    private synchronized Process startServer() throws IOException {
        // Launch the child with the same JDK and classpath as the watchdog.
        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        ProcessBuilder builder = new ProcessBuilder(java,
            "-Djava.rmi.server.hostname=" + host,
            "-Djava.util.logging.config.file=" + System.getProperty("java.util.logging.config.file", "logging.properties"),
            "-cp", System.getProperty("java.class.path"), "Server");
        builder.inheritIO(); // Child output appears in this terminal.
        server = builder.start();
        logger.info("Started server PID=" + server.pid());
        return server;
    }

    private boolean checkHealth() {
        try {
            Registry registry = LocateRegistry.getRegistry(host, 1099, new TimeoutSocketFactory());
            PrimeService service = (PrimeService) registry.lookup("PrimeService");
            return service.ping();
        } catch (java.rmi.RemoteException | java.rmi.NotBoundException e) {
            logger.warning("Health check failed: " + e);
            return false;
        }
    }

    private void checkHealthSafely() {
        try {
            checkAndRecover();
        } catch (Exception e) {
            // An exception escaping a scheduled task stops subsequent executions.
            logger.log(Level.WARNING, "Watchdog check failed", e);
        }
    }

    private synchronized void checkAndRecover() throws IOException, InterruptedException {
        // TODO: Detect a terminated process and start a replacement after a delay.
        // TODO: Count consecutive failed health checks; reset on success.
        // TODO: At FAILURE_THRESHOLD, terminate the unresponsive child,
        // wait for confirmed exit, delay, restart, and allow startup grace.
        // Never start a second server while the previous child is alive.
        // Baseline only observes failures; it does not recover.
        if (!server.isAlive()) {
            logger.warning("Server exited; recovery not implemented");
        } else if (checkHealth()) {
            logger.info("Server healthy PID=" + server.pid());
        }
    }

    private void stop() {
        monitor.shutdownNow();
        synchronized (this) {
            if (server != null && server.isAlive()) server.destroyForcibly();
        }
    }

    public static void main(String[] args) throws IOException {
        Watchdog watchdog = new Watchdog(args.length > 0 ? args[0] : "localhost");
        Runtime.getRuntime().addShutdownHook(new Thread(watchdog::stop));
        watchdog.startServer();
        // Initial startup grace: 5 seconds. Wait 2 seconds after each check.
        watchdog.monitor.scheduleWithFixedDelay(watchdog::checkHealthSafely, 5, 2, TimeUnit.SECONDS);
    }
}
