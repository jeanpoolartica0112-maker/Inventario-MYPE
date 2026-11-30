package pe.edu.utp.mypeinventario.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Protege la API: exige sesión, cabecera X-Mype-Client y origen permitido
 * en las operaciones que escriben datos.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {
    private static final Set<String> SAFE_METHODS = Set.of("GET", "HEAD", "OPTIONS");
    private static final String LOGIN_ROUTE = "/api/auth/login";
    private static final String COMERCIANTES_ROUTE = "/api/comerciantes";

    private final Set<String> origins;

    public WebConfig(@Value("${app.allowed-origins:http://localhost:8080,http://127.0.0.1:8080,http://localhost:3000,http://localhost:5173}") String values) {
        origins = new HashSet<>(Arrays.asList(values.split(",")));
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new ApiGuard()).addPathPatterns("/api/**");
    }

    private final class ApiGuard implements HandlerInterceptor {
        @Override
        public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException {
            response.setHeader("Cache-Control", "no-store");
            response.setHeader("X-Content-Type-Options", "nosniff");
            if (!isSafe(request) && !validWrite(request, response)) {
                return false;
            }
            String route = request.getRequestURI().substring(request.getContextPath().length());
            if (LOGIN_ROUTE.equals(route)) {
                return true;
            }
            if (!hasSession(request)) {
                return reject(response, 401, "Inicia sesión para continuar");
            }
            // El avance trabaja con una tienda. El alta multiempresa queda fuera del alcance.
            if (COMERCIANTES_ROUTE.equals(route) && !"GET".equals(request.getMethod())) {
                return reject(response, 403, "El avance utiliza una tienda de demostración");
            }
            return true;
        }

        private boolean isSafe(HttpServletRequest request) {
            return SAFE_METHODS.contains(request.getMethod());
        }

        private boolean validWrite(HttpServletRequest request, HttpServletResponse response) throws IOException {
            String origin = request.getHeader("Origin");
            if (origin != null && !origins.contains(origin)) {
                return reject(response, 403, "Origen no autorizado");
            }
            if (!"web".equals(request.getHeader("X-Mype-Client"))) {
                return reject(response, 403, "Falta cabecera X-Mype-Client");
            }
            return true;
        }

        private boolean hasSession(HttpServletRequest request) {
            var session = request.getSession(false);
            return session != null && session.getAttribute("user") != null;
        }

        private boolean reject(HttpServletResponse response, int code, String text) throws IOException {
            response.setStatus(code);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"error\":\"" + text + "\"}");
            return false;
        }
    }
}
