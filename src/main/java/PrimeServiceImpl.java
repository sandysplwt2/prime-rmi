import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

// Export an object that implements the remote interface.
public class PrimeServiceImpl extends UnicastRemoteObject
        implements PrimeService {

    public PrimeServiceImpl() throws RemoteException {
        super(1100); // TCP port for remote method calls
    }

    // Runs on the server, not the client.
    public boolean isPrime(long n) {
        // Log each invocation to show where the computation occurs.
        System.out.println("Received remote request: isPrime(" + n + ")");
        if (n < 2) return false;
        // Test divisors through sqrt(n), avoiding overflow.
        for (long d = 2; d <= n / d; d++) {
            if (n % d == 0) return false;
        }
        return true;
    }
}
