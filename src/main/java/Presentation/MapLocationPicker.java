package Presentation;

import java.awt.Desktop;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.function.BiConsumer;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;


public final class MapLocationPicker {
    private MapLocationPicker() { }

    public static void pick(java.awt.Component parent, BiConsumer<Double, Double> onSelected) {
        if (!Desktop.isDesktopSupported() || !Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
            JOptionPane.showMessageDialog(parent, "A browser is required to choose a location.");
            return;
        }
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            server.createContext("/", exchange -> {
                if (!"/".equals(exchange.getRequestURI().getPath())) {
                    respond(exchange, 404, "Not found", "text/plain");
                    return;
                }
                respond(exchange, 200, html(), "text/html; charset=UTF-8");
            });
            server.createContext("/select", exchange -> {
                try {
                    String query = exchange.getRequestURI().getRawQuery();
                    String[] values = query == null ? new String[0] : query.split("&");
                    if (values.length != 2) throw new IllegalArgumentException("Missing coordinates");
                    double lat = Double.parseDouble(URLDecoder.decode(values[0].split("=", 2)[1], "UTF-8"));
                    double lon = Double.parseDouble(URLDecoder.decode(values[1].split("=", 2)[1], "UTF-8"));
                    if (!Double.isFinite(lat) || !Double.isFinite(lon) || Math.abs(lat) > 90 || Math.abs(lon) > 180)
                        throw new IllegalArgumentException("Invalid location");
                    respond(exchange, 200, "Location saved. You may close this browser tab and return to Violet.", "text/plain");
                    SwingUtilities.invokeLater(() -> onSelected.accept(lat, lon));
                    new Thread(() -> { try { Thread.sleep(1000); } catch (InterruptedException ignored) { } server.stop(0); }).start();
                } catch (Exception ex) {
                    respond(exchange, 400, "Please choose a valid point on the map.", "text/plain");
                }
            });
            server.start();
            Desktop.getDesktop().browse(URI.create("http://127.0.0.1:" + server.getAddress().getPort() + "/"));
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(parent, "Could not open map: " + ex.getMessage());
        }
    }

    private static void respond(HttpExchange exchange, int status, String body, String contentType) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(status, bytes.length);
        try (java.io.OutputStream out = exchange.getResponseBody()) { out.write(bytes); }
    }

    private static String html() {
        return "<!doctype html><html><head><meta charset='utf-8'><meta name='viewport' content='width=device-width,initial-scale=1'>"
            + "<title>Violet - Choose location</title>"
            + "<link rel='stylesheet' href='https://unpkg.com/leaflet@1.9.4/dist/leaflet.css'>"
            + "<style>body{margin:0;font-family:Arial;background:#f8f6fc;color:#33204a}header{padding:15px}#map{height:75vh}"
            + "button{margin:12px;padding:13px 25px;background:#7335e8;color:white;border:0;border-radius:8px;cursor:pointer}"
            + "button:disabled{opacity:.5;cursor:not-allowed}#status{display:block;padding:0 14px 12px;font-size:14px}"
            + "</style></head><body><header><b>Violet - Select a location</b><p>Click the map to place a pin, then press Save location.</p></header>"
            + "<div id='map'></div><button id='locate'>Use my current location</button>"
            + "<button id='save' disabled>Save location</button><span id='chosen'></span><span id='status'></span>"
            + "<script src='https://unpkg.com/leaflet@1.9.4/dist/leaflet.js'></script><script>"
            + "const map=L.map('map').setView([32.2211,35.2544],13);"
            + "L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png',{attribution:'&copy; OpenStreetMap contributors'}).addTo(map);"
            + "let point=null,marker=null;const save=document.getElementById('save');"
            + "const chosen=document.getElementById('chosen'),status=document.getElementById('status');"
            + "function setPoint(p){point=p;if(marker)marker.setLatLng(p);else marker=L.marker(p).addTo(map);"
            + "save.disabled=false;chosen.textContent=p.lat.toFixed(5)+', '+p.lng.toFixed(5);}"
            + "map.on('click',e=>{setPoint(e.latlng);status.textContent='Location selected manually.';});"
            + "document.getElementById('locate').onclick=()=>{"
            + "if(!navigator.geolocation){status.textContent='Location detection is unavailable. Click the map instead.';return;}"
            + "status.textContent='Finding your location... Please allow location access in your browser.';"
            + "navigator.geolocation.getCurrentPosition(pos=>{"
            + "const p=L.latLng(pos.coords.latitude,pos.coords.longitude);setPoint(p);map.setView(p,16);"
            + "status.textContent='Location found (accuracy about '+Math.round(pos.coords.accuracy)+' metres). Check the pin, then save.';"
            + "},err=>{status.textContent='Could not detect your location: '+err.message+'. Click the map to choose manually.';},"
            + "{enableHighAccuracy:true,timeout:15000,maximumAge:0});};"
            + "document.getElementById('save').onclick=()=>{if(point)location.href='/select?lat='+point.lat+'&lon='+point.lng;};"
            + "</script></body></html>";
    }
}
