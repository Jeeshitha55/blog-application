//package com.example.blog.controller;
//
//import org.springframework.http.HttpStatus;
//import org.springframework.security.access.AccessDeniedException;
//import org.springframework.web.bind.annotation.ControllerAdvice;
//import org.springframework.web.bind.annotation.ExceptionHandler;
//import org.springframework.web.bind.annotation.ResponseStatus;
//
//@ControllerAdvice
//public class AccessDeniedExceptionHandler {
//
//    @ExceptionHandler(AccessDeniedException.class)
//    @ResponseStatus(HttpStatus.FORBIDDEN)
//    public String handleAccessDeniedException(
//            AccessDeniedException exception) {
//
//        System.out.println("CUSTOM ACCESS DENIED HANDLER CALLED!");
//
//        return "access-denied";
//    }
//}