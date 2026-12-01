import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class Client {
    public static void main(String[] args) throws Exception {
        // Create a registry reference (no network call yet).
        // args[0]: server hostname or IP; 1099: registry TCP port.
        System.out.println("Connecting to PrimeService on " + args[0]);
        Registry registry =
            LocateRegistry.getRegistry(args[0], 1099);
        // Contact the registry to retrieve the service stub.
        PrimeService primeService =
            (PrimeService) registry.lookup("PrimeService");
        // Invoke methods on the remote object via the stub.
        System.out.println("isPrime(97) = " + primeService.isPrime(97));
        System.out.println("isPrime(100) = " + primeService.isPrime(100));
    }
}
