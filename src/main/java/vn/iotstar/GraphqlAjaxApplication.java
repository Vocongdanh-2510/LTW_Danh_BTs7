package vn.iotstar;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.boot.web.context.WebServerApplicationContext;
import org.springframework.context.event.EventListener;

import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;
import java.util.Locale;

@SpringBootApplication
public class GraphqlAjaxApplication {

    public static void main(String[] args) {
        SpringApplication.run(GraphqlAjaxApplication.class, args);
    }

    /**
     * Automatically opens the home page in the default browser once the embedded web server is ready.
     */
    @EventListener(ApplicationReadyEvent.class)
    public void openBrowserOnStartup(ApplicationReadyEvent event) {
        if (!(event.getApplicationContext() instanceof WebServerApplicationContext webContext)) {
            return;
        }
        int port = webContext.getWebServer().getPort();
        String url = "http://localhost:" + port + "/";
        try {
            if (!java.awt.GraphicsEnvironment.isHeadless()
                    && Desktop.isDesktopSupported()
                    && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(URI.create(url));
                return;
            }
            String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
            if (os.contains("win")) {
                new ProcessBuilder("cmd", "/c", "start", "", url).start();
            } else if (os.contains("mac")) {
                new ProcessBuilder("open", url).start();
            } else {
                new ProcessBuilder("xdg-open", url).start();
            }
        } catch (IOException ex) {
            System.err.println("Could not open browser automatically: " + ex.getMessage());
        }
    }
}
