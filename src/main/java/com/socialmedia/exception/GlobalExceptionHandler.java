package com.socialmedia.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

//    private Map<String, Object> body(HttpStatus status, String message) {
//        Map<String, Object> body = new LinkedHashMap<>();
//        body.put("timestamp", LocalDateTime.now().toString());
//        body.put("status", status.value());
//        body.put("error", status.getReasonPhrase());
//        body.put("message", message);
//        return body;
//    }
//    @ExceptionHandler(GroupNotFoundException.class)
//    public ResponseEntity<Map<String, Object>> handleGroupNotFound(GroupNotFoundException ex) {
//        return ResponseEntity.status(HttpStatus.NOT_FOUND)
//                .body(body(HttpStatus.NOT_FOUND, ex.getMessage()));
//    }
//    @ExceptionHandler(LikeAlreadyExistsException.class)
//    public ResponseEntity<Map<String, Object>> handleAlreadyExists(LikeAlreadyExistsException ex) {
//        return ResponseEntity.status(HttpStatus.CONFLICT).body(body(HttpStatus.CONFLICT, ex.getMessage()));
//    }
//
//    @ExceptionHandler(LikeNotFoundException.class)
//    public ResponseEntity<Map<String, Object>> handleNotFound(LikeNotFoundException ex) {
//        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body(HttpStatus.NOT_FOUND, ex.getMessage()));
//    }
//    @ExceptionHandler(UserNotFoundException.class)
//    public ResponseEntity<Map<String, Object>> handleUserNotFound(UserNotFoundException ex) {
//        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body(HttpStatus.NOT_FOUND, ex.getMessage()));
//    }
//
//    @ExceptionHandler(SelfFriendRequestException.class)
//    public ResponseEntity<Map<String, Object>> handleSelfFriendRequest(SelfFriendRequestException ex) {
//        return ResponseEntity.badRequest().body(body(HttpStatus.BAD_REQUEST, ex.getMessage()));
//    }
//
//    @ExceptionHandler(FriendRequestAlreadyExistsException.class)
//    public ResponseEntity<Map<String, Object>> handleFriendRequestAlreadyExists(
//            FriendRequestAlreadyExistsException ex) {
//        return ResponseEntity.status(HttpStatus.CONFLICT).body(body(HttpStatus.CONFLICT, ex.getMessage()));
//    }
//    @ExceptionHandler(AlreadyFriendsException.class)
//    public ResponseEntity<Map<String, Object>> handleAlreadyFriends(AlreadyFriendsException ex) {
//        return ResponseEntity.status(HttpStatus.CONFLICT).body(body(HttpStatus.CONFLICT, ex.getMessage()));
//    }
//
//    @ExceptionHandler(FriendRequestNotFoundException.class)
//    public ResponseEntity<Map<String, Object>> handleFriendRequestNotFound(FriendRequestNotFoundException ex) {
//        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body(HttpStatus.NOT_FOUND, ex.getMessage()));
//    }
//
//    @ExceptionHandler(UnauthorizedFriendActionException.class)
//    public ResponseEntity<Map<String, Object>> handleUnauthorizedFriendAction(UnauthorizedFriendActionException ex) {
//        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body(HttpStatus.FORBIDDEN, ex.getMessage()));
//    }
//
//    @ExceptionHandler(FriendRequestNotPendingException.class)
//    public ResponseEntity<Map<String, Object>> handleFriendRequestNotPending(FriendRequestNotPendingException ex) {
//        return ResponseEntity.badRequest().body(body(HttpStatus.BAD_REQUEST, ex.getMessage()));
//    }
//
//    @ExceptionHandler(FriendshipNotFoundException.class)
//    public ResponseEntity<Map<String, Object>> handleFriendshipNotFound(FriendshipNotFoundException ex) {
//        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body(HttpStatus.NOT_FOUND, ex.getMessage()));
//    }
//
//    @ExceptionHandler(NotFriendsException.class)
//    public ResponseEntity<Map<String, Object>> handleNotFriends(NotFriendsException ex) {
//        return ResponseEntity.badRequest().body(body(HttpStatus.BAD_REQUEST, ex.getMessage()));
//    }
//
//    @ExceptionHandler(SelfMessageException.class)
//    public ResponseEntity<Map<String, Object>> handleSelfMessage(SelfMessageException ex) {
//        return ResponseEntity.badRequest().body(body(HttpStatus.BAD_REQUEST, ex.getMessage()));
//    }
//
//    @ExceptionHandler(EmptyMessageException.class)
//    public ResponseEntity<Map<String, Object>> handleEmptyMessage(EmptyMessageException ex) {
//        return ResponseEntity.badRequest().body(body(HttpStatus.BAD_REQUEST, ex.getMessage()));
//    }
//
//    @ExceptionHandler(MessageTooLongException.class)
//    public ResponseEntity<Map<String, Object>> handleMessageTooLong(MessageTooLongException ex) {
//        return ResponseEntity.badRequest().body(body(HttpStatus.BAD_REQUEST, ex.getMessage()));
//    }
//
//
//    @ExceptionHandler(Exception.class)
//    public ResponseEntity<Map<String, Object>> handleGeneral(Exception ex) {
//        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                .body(body(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong: " + ex.getMessage()));
//    }

    //Dibyadarshi's
//    @ExceptionHandler(IllegalArgumentException.class)
//    public ResponseEntity<?> handleBadRequest(Exception ex) {
//        return ResponseEntity.badRequest().body(ex.getMessage());
//    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleAll(Exception ex) {
        return ResponseEntity.status(500).body("Internal Server Error");
    }

//    private ResponseEntity<Map<String, Object>> build(HttpStatus status, String message) {
//        Map<String, Object> body = new LinkedHashMap<>();
//        body.put("timestamp", LocalDateTime.now().toString());
//        body.put("status", status.value());
//        body.put("error", status.getReasonPhrase());
//        body.put("message", message);
//        return ResponseEntity.status(status).body(body);
//    }
}
