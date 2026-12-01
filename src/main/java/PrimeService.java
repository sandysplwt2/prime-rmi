import java.rmi.Remote;
import java.rmi.RemoteException;

// Shared contract for methods callable across JVMs.
public interface PrimeService extends Remote {
    // RemoteException reports RMI communication failures.
    boolean isPrime(long n) throws RemoteException;
}
