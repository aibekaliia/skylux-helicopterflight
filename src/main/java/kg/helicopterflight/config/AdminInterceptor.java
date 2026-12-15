package kg.helicopterflight.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

/** Lets only the admin into /admin/** (role ADMIN is checked in the session). */
public class AdminInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        HttpSession session = request.getSession(false);
        boolean isAdmin = session != null && "ADMIN".equals(session.getAttribute(SessionKeys.ROLE));
        if (!isAdmin) {
            response.sendRedirect(request.getContextPath() + "/login?next=/admin");
            return false;
        }
        return true;
    }
}
