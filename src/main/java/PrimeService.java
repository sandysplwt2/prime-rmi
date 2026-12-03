import java.rmi.Remote;
import java.rmi.RemoteException;

// Shared contract for methods callable across JVMs.
public interface PrimeService extends Remote {
    // RemoteException reports RMI communication failures.
    boolean isPrime(long n) throws RemoteException;
    // Count primes in the inclusive range.
    long countPrimes(long start, long end) throws RemoteException;

    // Request object contains the range and result.
    long countPrimes(PrimeRequest request) throws RemoteException;
    boolean ping() throws RemoteException;
}
