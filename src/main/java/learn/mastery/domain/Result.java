package learn.mastery.domain;

public class Result<T> extends Response {

    public Result() {
        super();
        this.payload = null;
    }

    public Result(Result<T> result) {
        super(result);
        this.payload = result.getPayload();
    }

    private T payload;

    public T getPayload() {
        return payload;
    }

    public void setPayload(T payload) {
        this.payload = payload;
    }
}
