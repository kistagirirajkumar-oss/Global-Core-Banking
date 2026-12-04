package com.tap.gcbwmp.security;
import jakarta.servlet.*;import jakarta.servlet.http.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import com.tap.gcbwmp.repository.UserRepository;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
 private final JwtService jwt;private final CustomUserDetailsService users;private final UserRepository userRepository;
 public JwtAuthenticationFilter(JwtService jwt,CustomUserDetailsService users,UserRepository userRepository){this.jwt=jwt;this.users=users;this.userRepository=userRepository;}
 @Override protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain chain)throws ServletException,IOException{
  String token=null; if(req.getCookies()!=null)for(Cookie c:req.getCookies())if("GCB_SESSION".equals(c.getName()))token=c.getValue();
  if(token!=null&&SecurityContextHolder.getContext().getAuthentication()==null)try{String email=jwt.subject(token);var user=userRepository.findByEmailIgnoreCase(email).orElseThrow();if(!user.isActive()||user.getTokenVersion()!=jwt.tokenVersion(token))throw new IllegalArgumentException("Expired login session");UserDetails u=users.loadUserByUsername(email);var auth=new UsernamePasswordAuthenticationToken(u,null,u.getAuthorities());auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(req));SecurityContextHolder.getContext().setAuthentication(auth);}catch(RuntimeException ignored){ }
  chain.doFilter(req,res);
 }
}
