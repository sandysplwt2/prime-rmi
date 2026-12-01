import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class Server {
    public static void main(String[] args) throws Exception {
        // Start the naming service on TCP port 1099.
        Registry registry =
            LocateRegistry.createRegistry(1099);
        // Create and export the service on port 1100.
        PrimeService primeService = new PrimeServiceImpl();
        // Publish the remote reference under a known name.
        registry.rebind("PrimeService", primeService);
        System.out.println("PrimeService server ready");
    }
}
