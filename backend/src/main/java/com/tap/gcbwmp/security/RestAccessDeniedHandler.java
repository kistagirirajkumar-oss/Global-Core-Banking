package com.tap.gcbwmp.security;
import jakarta.servlet.http.*;import org.springframework.security.access.AccessDeniedException;import org.springframework.security.web.access.AccessDeniedHandler;import org.springframework.stereotype.Component;import java.io.IOException;
@Component public class RestAccessDeniedHandler implements AccessDeniedHandler {
 private final RestAuthenticationEntryPoint errors;public RestAccessDeniedHandler(RestAuthenticationEntryPoint errors){this.errors=errors;}
 @Override public void handle(HttpServletRequest request,HttpServletResponse response,AccessDeniedException e)throws IOException{errors.write(request,response,403,"Forbidden","Access denied");}
}
