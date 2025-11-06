package osproj;

public class ReservationAgent implements Runnable {

    private final int threadId;
    private final SeatMap seatMap;
    private final ReservationApp gui;
    private final int targetSeatId;
    private final DelayControl delayControl;
    private final PauseController pauseController;

    public ReservationAgent(int threadId, SeatMap seatMap, ReservationApp gui,
                            int targetSeatId, DelayControl delayControl, PauseController pauseController) {
        this.threadId = threadId;
        this.seatMap = seatMap;
        this.gui = gui;
        this.targetSeatId = targetSeatId;
        this.delayControl = delayControl;
        this.pauseController = pauseController;
    }

    @Override
    public void run() {
        // notify GUI that simulation started (only sets base time)
        if (gui != null) gui.notifySimulationStarted();

        long startTime = System.currentTimeMillis();
        try {
            // TIME-OF-CHECK
            boolean available = seatMap.isAvailable(targetSeatId);
            gui.log("Thread " + threadId + " checked seat " + targetSeatId + ": " + (available ? "Available" : "TAKEN"));

            // Pause if required
            pauseController.waitIfPaused();

            // Simulated delay (TOCTOU window)
            Thread.sleep(delayControl.getDelayMs());

            pauseController.waitIfPaused();

            // TIME-OF-USE
            boolean success = seatMap.tryReserve(targetSeatId, threadId);
            long duration = System.currentTimeMillis() - startTime;

            int currentHolder = seatMap.getCurrentHolder(targetSeatId);

            if (success) {
                gui.log("Thread " + threadId + " RESERVED seat " + targetSeatId + " (SUCCESS) - Time: " + duration + "ms");
                gui.updateSeatButton(targetSeatId, threadId);
                gui.incrementThreadSuccess(threadId);
            } else {
                // Only flash if lost race to another thread (not manual)
                if (currentHolder > 0 && currentHolder != threadId) {
                    gui.flashSeatButton(targetSeatId);
                }
                gui.log("Thread " + threadId + " FAILED to reserve seat " + targetSeatId +
                        " (Lost race to T" + currentHolder + ") - Time: " + duration + "ms");
                gui.updateSeatButton(targetSeatId, currentHolder);
                // if currentHolder is -1 (manual), we could log that specifically
                gui.incrementThreadFailure(threadId);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
