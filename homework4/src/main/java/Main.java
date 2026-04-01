import app.LaunchService;
import app.Menu;
import cache.CacheManager;
import cache.FileStorage;
import client.HttpClient;
import parser.FilterBuilder;
import parser.LaunchParser;

public class Main {
    public static void main(String[] args) {
        FileStorage storage = new FileStorage("/Users/sdtim/IdeaProjects/HSE/HseJava/homework4/cache/");
        CacheManager cache = new CacheManager(storage);
        HttpClient client = new HttpClient();
        LaunchParser parser = new LaunchParser();
        FilterBuilder builder = new FilterBuilder();
        LaunchService service = new LaunchService(client, parser, builder, cache);
        Menu menu = new Menu(service);
        menu.run();
    }
}
