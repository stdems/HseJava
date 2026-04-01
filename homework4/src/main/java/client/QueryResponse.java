package client;

import model.Launch;
import java.util.List;

public class QueryResponse {
    private List<Launch> docs;

    public QueryResponse() {}

    public List<Launch> getDocs() { return docs; }
}
