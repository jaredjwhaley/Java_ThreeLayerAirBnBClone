package learn.mastery.domain;

import java.util.ArrayList;
import java.util.List;

public class Response {

    private ArrayList<String> messages = new ArrayList<>();

    public Response(){}
    public Response(Response response){
        this.messages = new ArrayList<>(response.getErrorMessages());
    }

    public boolean isSuccess() {
        return messages.isEmpty();
    }

    public List<String> getErrorMessages() {
        return new ArrayList<>(messages);
    }

    public void addErrorMessage(String message) {
        messages.add(message);
    }
}
