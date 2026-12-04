package com.tap.gcbwmp.security;
import com.fasterxml.jackson.databind.ObjectMapper;import com.tap.gcbwmp.dto.ApiDtos.ErrorResponse;import jakarta.servlet.http.*;import org.springframework.http.MediaType;import org.springframework.security.core.AuthenticationException;import org.springframework.security.web.AuthenticationEntryPoint;import org.springframework.stereotype.Component;import java.io.IOException;import java.time.Instant;
@Component public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {
 private final ObjectMapper mapper;public RestAuthenticationEntryPoint(ObjectMapper mapper){this.mapper=mapper;}
 @Override public void commence(HttpServletRequest request,HttpServletResponse response,AuthenticationException e)throws IOException{write(request,response,401,"Unauthorized","Authentication required");}
 void write(HttpServletRequest req,HttpServletResponse res,int status,String error,String message)throws IOException{res.setStatus(status);res.setContentType(MediaType.APPLICATION_JSON_VALUE);mapper.writeValue(res.getOutputStream(),new ErrorResponse(Instant.now(),status,error,message,req.getRequestURI()));}
}
