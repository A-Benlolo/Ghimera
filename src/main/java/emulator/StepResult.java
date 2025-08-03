package emulator;

public class StepResult {
    public enum Status {
        FINISH,
        ERROR,
        FALLTHROUGH,
        ADDRESS_JUMP,
        PCODE_JUMP;
    }
    public long value;
    public Status status;
    
    public StepResult() {
        this.status = Status.FINISH;
        this.value = 0l;
    }
    
    public StepResult(Status status, long value) {
        this.status = status;
        this.value = value;
    }
}
