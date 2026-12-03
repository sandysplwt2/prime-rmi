import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Client {
    private static final Logger logger = Logger.getLogger(Client.class.getName());
    private final String host;
    private PrimeService service;

    public Client(String host) { this.host = host; }

    private PrimeService connect() throws RemoteException, NotBoundException {
        // Apply timeouts to registry lookup as well as service invocations.
        Registry registry = LocateRegistry.getRegistry(host, 1099, new TimeoutSocketFactory());
        return (PrimeService) registry.lookup("PrimeService");
    }

    private long countWithRecovery(long start, long end)
            throws RemoteException, NotBoundException, InterruptedException {
        // TODO: Implement bounded retries, invalidate the stub on failure,
        // wait between attempts, and obtain a fresh stub before retrying.
        // This baseline makes only one attempt and retains its cached stub.
        if (service == null) service = connect();
        return service.countPrimes(start, end);
    }

    public static void main(String[] args) throws InterruptedException {
        Client client = new Client(args.length > 0 ? args[0] : "localhost");
        while (true) {
            try {
                System.out.println("countPrimes(2, 100) = " + client.countWithRecovery(2, 100));
            } catch (RemoteException | NotBoundException e) {
                logger.log(Level.WARNING, "Request failed", e);
            }
            // Continue polling even if one cycle fails.
            Thread.sleep(2000);
        }
    }
}
