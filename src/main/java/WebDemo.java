import io.javalin.Javalin;
import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;

public class WebDemo {
    public static void main(String[] args) throws URISyntaxException, IOException {
//        Javalin app=Javalin.create(config->{
//        config.routes.get("/",ctx-> ctx.html("<h1>Hello from Java</h1>"));
//        }).start(7070);

        Greetings hello = new Greetings("Hello Everyone, Welcome to Bhumi's World!!");
        Javalin app=Javalin.create(config-> {
            config.routes.get("/", ctx -> {
                ctx.html("<h1>" + hello.getMessage() + "</h1>");
            });
        }).start(7070);

        if (Desktop.isDesktopSupported()) {
            Desktop.getDesktop().browse(new URI("http://localhost:7070"));
        }
    }
}

//    private static void handle(@NotNull Context ctx) {
//        Greetings hello = new Greetings("Hello from CodeAtlas");
//        "<h1>" + hello.getMessage() + "</h1>";

