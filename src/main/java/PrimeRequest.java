import java.io.Serializable;

// Shared request type used by both client and server.
public class PrimeRequest implements Serializable {
    // Identifies the serialization version of this class.
    private static final long serialVersionUID = 1L;
    public long start;
    public long end;
    public long result;
}
