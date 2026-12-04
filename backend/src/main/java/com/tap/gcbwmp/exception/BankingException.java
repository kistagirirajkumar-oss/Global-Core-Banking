package com.tap.gcbwmp.exception;
import org.springframework.http.HttpStatus;
public class BankingException extends RuntimeException {
 private final HttpStatus status;
 public BankingException(HttpStatus status,String message){super(message);this.status=status;}
 public HttpStatus getStatus(){return status;}
 public static BankingException notFound(String msg){return new BankingException(HttpStatus.NOT_FOUND,msg);}
 public static BankingException forbidden(String msg){return new BankingException(HttpStatus.FORBIDDEN,msg);}
 public static BankingException conflict(String msg){return new BankingException(HttpStatus.CONFLICT,msg);}
 public static BankingException badRequest(String msg){return new BankingException(HttpStatus.BAD_REQUEST,msg);}
}
