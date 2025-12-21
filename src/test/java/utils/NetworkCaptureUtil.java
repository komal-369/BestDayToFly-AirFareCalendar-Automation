package utils;

import io.github.filelize.Filelizer;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.devtools.DevTools;
import org.openqa.selenium.devtools.v123.network.Network;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.util.Base64;
import java.util.Optional;

public class NetworkCaptureUtil {

    public static void startNetworkCapture(ChromeDriver driver,
                                           String title){

        DevTools devTools = driver.getDevTools();
        devTools.createSession();

        devTools.send(Network.enable(
                Optional.empty(),
                Optional.empty(),
                Optional.empty()
        ));
        final String siteTitle = title;

        devTools.addListener(Network.responseReceived(), responseReceived -> {
            try {
                Network.GetResponseBodyResponse body = null;

                // Wrap getResponseBody in try-catch to avoid crashing on missing bodies
                try {
                    body = devTools.send(Network.getResponseBody(responseReceived.getRequestId()));
                } catch (Exception ignored) {
                    // Some responses don't have a body, just skip
                }

                if (body != null && body.getBody() != null) {
                    String json = body.getBase64Encoded()
                            ? new String(Base64.getDecoder().decode(body.getBody()))
                            : body.getBody();
                    if (!(
                            (json.contains("\"crId\"") && json.contains("\"fares\""))
                                    || json.contains("\"journeyType\"")
                    )) {
                        return; // ignore noise
                    }


                    JsonObject obj = JsonParser.parseString(json).getAsJsonObject();
                        //System.out.println(obj);

                        try {
                            Filelizer filelizer = new Filelizer("output/json/");
                            String fileName = siteTitle + "_response";
                            filelizer.save(fileName, obj.toString());
                            devTools.send(Network.disable());
                        } catch (Exception e) {
                            System.err.println("❌ File save failed: " + e.getMessage());
                        }


                    }

            }
            catch (Exception e) {
                e.printStackTrace();
            }
        });


    }
}

