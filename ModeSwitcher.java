package osproj;

/**
 * Factory class that creates the appropriate SeatMap implementation
 * based on the selected mode.
 */
public class ModeSwitcher {
    
    /**
     * Creates a SeatMap instance based on the given mode string.
     * 
     * @param mode The synchronization mode: "Locked", "LockFree", "Synchronized", or "ReadWriteLock"
     * @param totalSeats Number of seats in the map
     * @return A SeatMap implementation corresponding to the mode
     */
    public static SeatMap createSeatMap(String mode, int totalSeats) {
        if (mode == null) {
            System.err.println("Mode is null, defaulting to Locked");
            return new LockedSeatMap(totalSeats);
        }
        
        return switch (mode) {
            case "Locked" -> {
                System.out.println("Creating LockedSeatMap (ReentrantLock)");
                yield new LockedSeatMap(totalSeats);
            }
            case "LockFree" -> {
                System.out.println("Creating LockFreeSeatMap (AtomicReference + CAS)");
                yield new LockFreeSeatMap(totalSeats);
            }
            case "Synchronized" -> {
                System.out.println("Creating SynchronizedSeatMap (synchronized keyword)");
                yield new SynchronizedSeatMap(totalSeats);
            }
            case "ReadWriteLock" -> {
                System.out.println("Creating ReadWriteLockSeatMap (ReentrantReadWriteLock)");
                yield new ReadWriteLockSeatMap(totalSeats);
            }
            default -> {
                System.err.println("Unknown mode: " + mode + ", defaulting to Locked");
                yield new LockedSeatMap(totalSeats);
            }
        };
    }
    
    /**
     * Gets a description of what each mode does.
     * Useful for tooltips or help dialogs.
     */
    public static String getModeDescription(String mode) {
        return switch (mode) {
            case "Locked" -> 
                "Uses ReentrantLock for mutual exclusion. Simple and effective.";
            case "LockFree" -> 
                "Uses AtomicReference with compareAndSet (CAS). No locks, pure atomic operations.";
            case "Synchronized" -> 
                "Uses Java's synchronized keyword. Built-in monitor locks.";
            case "ReadWriteLock" -> 
                "Uses ReentrantReadWriteLock. Allows multiple readers, single writer.";
            default -> 
                "Unknown synchronization mode.";
        };
    }
}