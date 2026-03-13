package base.client.event.events;

public abstract class Cancellable implements Event {
    boolean canceled;

    public Cancellable() {
    }

    public void cancel() {
        this.setCanceled(true);
    }

    public boolean isCancelled() {
        return this.isCanceled();
    }

    public void setCancelled(boolean cancel) {
        this.setCanceled(cancel);
    }

    public boolean isCanceled() {
        return this.canceled;
    }

    public void setCanceled(boolean canceled) {
        this.canceled = canceled;
    }
}
