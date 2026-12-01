import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class Client {
    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : "localhost";
        try {
            System.out.println("Connecting to PrimeService on " + host);
            // Obtain the registry reference, then look up the remote stub.
            Registry registry = LocateRegistry.getRegistry(host, 1099);
            PrimeService primeService = (PrimeService) registry.lookup("PrimeService");
            System.out.println("isPrime(97) = " + primeService.isPrime(97));
            System.out.println("isPrime(100) = " + primeService.isPrime(100));

            PrimeRequest request = new PrimeRequest();
            request.start = 2;
            request.end = 100;
            request.result = -1; // Sentinel: result not yet available.

            // Ask the server to compute and update the result.
            primeService.countPrimes(request);
            System.out.println("Result: " + request.result);
        } catch (NotBoundException e) {
            System.err.println("PrimeService is not registered: " + e.getMessage());
            System.exit(1);
        } catch (RemoteException e) {
            System.err.println("RMI communication failed: " + e.getMessage());
            System.exit(1);
        }
    }
}
