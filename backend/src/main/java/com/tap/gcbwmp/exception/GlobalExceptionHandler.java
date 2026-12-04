package com.tap.gcbwmp.exception;
import com.tap.gcbwmp.dto.ApiDtos.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.stream.Collectors;
@RestControllerAdvice
public class GlobalExceptionHandler {
 @ExceptionHandler(BankingException.class) ResponseEntity<ErrorResponse> banking(BankingException e,HttpServletRequest r){return response(e.getStatus(),e.getMessage(),r);}
 @ExceptionHandler(MethodArgumentNotValidException.class) ResponseEntity<ErrorResponse> validation(MethodArgumentNotValidException e,HttpServletRequest r){String msg=e.getBindingResult().getFieldErrors().stream().map(x->x.getField()+": "+x.getDefaultMessage()).distinct().collect(Collectors.joining("; "));return response(HttpStatus.BAD_REQUEST,msg,r);}
 @ExceptionHandler(OptimisticLockingFailureException.class) ResponseEntity<ErrorResponse> locking(Exception e,HttpServletRequest r){return response(HttpStatus.CONFLICT,"Account changed concurrently. Please retry the transfer.",r);}
 @ExceptionHandler({AccessDeniedException.class}) ResponseEntity<ErrorResponse> forbidden(Exception e,HttpServletRequest r){return response(HttpStatus.FORBIDDEN,"Access denied",r);}
 @ExceptionHandler({AuthenticationCredentialsNotFoundException.class}) ResponseEntity<ErrorResponse> unauthorized(Exception e,HttpServletRequest r){return response(HttpStatus.UNAUTHORIZED,"Authentication required",r);}
 @ExceptionHandler(org.springframework.dao.DataIntegrityViolationException.class) ResponseEntity<ErrorResponse> duplicate(Exception e,HttpServletRequest r){return response(HttpStatus.CONFLICT,"A record with those unique details already exists",r);}
 @ExceptionHandler(Exception.class) ResponseEntity<ErrorResponse> generic(Exception e,HttpServletRequest r){return response(HttpStatus.INTERNAL_SERVER_ERROR,"An unexpected error occurred",r);}
 private ResponseEntity<ErrorResponse> response(HttpStatus s,String m,HttpServletRequest r){return ResponseEntity.status(s).body(new ErrorResponse(Instant.now(),s.value(),s.getReasonPhrase(),m,r.getRequestURI()));}
}
