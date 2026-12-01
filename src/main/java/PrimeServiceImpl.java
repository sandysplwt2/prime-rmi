import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.logging.Logger;

public class PrimeServiceImpl extends UnicastRemoteObject
        implements PrimeService {
    // Name the logger after this class for per-class configuration.
    private static final Logger logger =
        Logger.getLogger(PrimeServiceImpl.class.getName());

    public PrimeServiceImpl() throws RemoteException {
        super(1100); // TCP port for remote method calls.
    }

    @Override
    public boolean isPrime(long n) {
        logger.fine(() -> "isPrime(" + n + ")");
        return isPrimeNumber(n);
    }

    // Local helper avoids logging every candidate in a range search.
    private boolean isPrimeNumber(long n) {
        if (n < 2) return false;
        // Test divisors through sqrt(n), avoiding overflow.
        for (long d = 2; d <= n / d; d++) {
            if (n % d == 0) return false;
        }
        return true;
    }

    @Override
    public long countPrimes(long start, long end) throws RemoteException {
        logger.fine(() -> "countPrimes(" + start + "," + end + ")");
        long count = 0;
        for (long n = Math.max(2, start); n <= end; n++) {
            if (isPrimeNumber(n)) count++;
            // Avoid overflow when end is Long.MAX_VALUE.
            if (n == end) break;
        }
        return count;
    }

    @Override
    public void countPrimes(PrimeRequest request) throws RemoteException {
        // Reuse the range-counting method from Part I.
        request.result = countPrimes(request.start, request.end);
        // Breakpoint here: inspect result before returning.
        logger.fine(() -> "Result: " + request.result);
    }
}
