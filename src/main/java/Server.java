import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Server {
    private static final Logger logger = Logger.getLogger(Server.class.getName());
    public static void main(String[] args) {
        try {
            // Start the naming service on TCP port 1099.
            Registry registry = LocateRegistry.createRegistry(1099);
            // Export the service on port 1100 and publish its reference.
            PrimeService primeService = new PrimeServiceImpl();
            registry.rebind("PrimeService", primeService);
            logger.info("PrimeService server ready");
        } catch (RemoteException e) {
            // Include the exception stack trace in the server log.
            logger.log(Level.SEVERE, "Unable to start PrimeService", e);
            System.exit(1);
        }
    }
}
