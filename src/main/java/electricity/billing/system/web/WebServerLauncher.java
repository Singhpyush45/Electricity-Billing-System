package electricity.billing.system.web;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.apache.catalina.Context;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.startup.Tomcat;
import org.apache.tomcat.util.descriptor.web.FilterDef;
import org.apache.tomcat.util.descriptor.web.FilterMap;

public final class WebServerLauncher {

    private WebServerLauncher() {}

    public static Tomcat startServer(int port) throws LifecycleException, IOException {
        Tomcat tomcat = new Tomcat();
        tomcat.setBaseDir(Files.createTempDirectory("ebs-tomcat-").toAbsolutePath().toString());
        tomcat.setPort(port);
        tomcat.getConnector();

        File docBase = new File("src/main/webapp");
        if (!docBase.exists()) {
            docBase = new File(System.getProperty("java.io.tmpdir"));
        }
        Context ctx = tomcat.addContext("", docBase.getAbsolutePath());

        FilterDef filterDef = new FilterDef();
        filterDef.setFilterName("AuthFilter");
        filterDef.setFilter(new AuthFilter());
        ctx.addFilterDef(filterDef);

        FilterMap filterMap = new FilterMap();
        filterMap.setFilterName("AuthFilter");
        filterMap.addURLPattern("/api/*");
        ctx.addFilterMap(filterMap);

        Path indexFile = Path.of("src/main/webapp/index.html");
        Tomcat.addServlet(ctx, "HomeServlet", new HttpServlet() {
            @Override
            protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
                resp.setContentType("text/html; charset=UTF-8");
                if (Files.isRegularFile(indexFile)) {
                    resp.getWriter().write(Files.readString(indexFile, StandardCharsets.UTF_8));
                } else {
                    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    resp.getWriter().write("<h1>Missing index.html</h1>");
                }
            }
        });
        ctx.addServletMappingDecoded("/", "HomeServlet");

        Tomcat.addServlet(ctx, "AuthServlet", new AuthServlet());
        ctx.addServletMappingDecoded("/api/auth/*", "AuthServlet");

        Tomcat.addServlet(ctx, "CustomerServlet", new CustomerServlet());
        ctx.addServletMappingDecoded("/api/customers/*", "CustomerServlet");

        Tomcat.addServlet(ctx, "BillServlet", new BillServlet());
        ctx.addServletMappingDecoded("/api/bills/*", "BillServlet");

        Tomcat.addServlet(ctx, "PaymentServlet", new PaymentServlet());
        ctx.addServletMappingDecoded("/api/payments/*", "PaymentServlet");

        tomcat.start();
        return tomcat;
    }

    public static void main(String[] args) throws LifecycleException, IOException {
        int port = Integer.parseInt(System.getenv().getOrDefault("EBS_WEB_PORT", "8080"));
        Tomcat tomcat = startServer(port);
        System.out.println("EBS Servlet Portal READY at http://localhost:" + port);
        tomcat.getServer().await();
    }
}