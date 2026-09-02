import io.javalin.Javalin;

public class Main {

    public static void main(String[] args) {

        Javalin app = Javalin.create(config -> {

            config.routes.get("/api/hello", ctx -> {
                ctx.result("Hello from CodeAtlas Java backend!");
            });

        }).start(7070);

        System.out.println("=================================");
        System.out.println("CODEATLAS IS RUNNING");
        System.out.println("=================================");
        System.out.println("Frontend: http://localhost:7070");
        System.out.println("API:      http://localhost:7070/api/hello");
    }
}