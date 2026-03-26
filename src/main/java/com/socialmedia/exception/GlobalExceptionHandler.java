package com.socialmedia.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // ── Helper: build consistent error response ───────────────────────────────
    private Map<String, Object> body(HttpStatus status, String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", message);
        return body;
    }

    // ════════════════════════════════════════════════════════════════════════
    // LIKE EXCEPTIONS (teammate's existing handlers — unchanged)
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Handles duplicate like errors.
     */
    @ExceptionHandler(LikeAlreadyExistsException.class)
    public ResponseEntity<Map<String, Object>> handleAlreadyExists(LikeAlreadyExistsException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(body(HttpStatus.CONFLICT, ex.getMessage()));
    }

    /**
     * Handles like-not-found errors.
     */
    @ExceptionHandler(LikeNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(LikeNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body(HttpStatus.NOT_FOUND, ex.getMessage()));
    }

    // ════════════════════════════════════════════════════════════════════════
    // USER EXCEPTIONS
    // ════════════════════════════════════════════════════════════════════════

    // 404 — User not found
    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleUserNotFound(UserNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body(HttpStatus.NOT_FOUND, ex.getMessage()));
    }

    // ════════════════════════════════════════════════════════════════════════
    // FRIEND EXCEPTIONS
    // ════════════════════════════════════════════════════════════════════════

    // 400 — Sending request to self
    @ExceptionHandler(SelfFriendRequestException.class)
    public ResponseEntity<Map<String, Object>> handleSelfFriendRequest(SelfFriendRequestException ex) {
        return ResponseEntity.badRequest().body(body(HttpStatus.BAD_REQUEST, ex.getMessage()));
    }

    // 409 — Request already exists
    @ExceptionHandler(FriendRequestAlreadyExistsException.class)
    public ResponseEntity<Map<String, Object>> handleFriendRequestAlreadyExists(
            FriendRequestAlreadyExistsException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(body(HttpStatus.CONFLICT, ex.getMessage()));
    }

    // 409 — Users are already friends
    @ExceptionHandler(AlreadyFriendsException.class)
    public ResponseEntity<Map<String, Object>> handleAlreadyFriends(AlreadyFriendsException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(body(HttpStatus.CONFLICT, ex.getMessage()));
    }

    // 404 — Friend request not found
    @ExceptionHandler(FriendRequestNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleFriendRequestNotFound(FriendRequestNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body(HttpStatus.NOT_FOUND, ex.getMessage()));
    }

    // 403 — Only receiver can accept/reject
    @ExceptionHandler(UnauthorizedFriendActionException.class)
    public ResponseEntity<Map<String, Object>> handleUnauthorizedFriendAction(UnauthorizedFriendActionException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body(HttpStatus.FORBIDDEN, ex.getMessage()));
    }

    // 400 — Request not in pending state
    @ExceptionHandler(FriendRequestNotPendingException.class)
    public ResponseEntity<Map<String, Object>> handleFriendRequestNotPending(FriendRequestNotPendingException ex) {
        return ResponseEntity.badRequest().body(body(HttpStatus.BAD_REQUEST, ex.getMessage()));
    }

    // 404 — No friendship exists between users
    @ExceptionHandler(FriendshipNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleFriendshipNotFound(FriendshipNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body(HttpStatus.NOT_FOUND, ex.getMessage()));
    }

    // 400 — Unfriend attempt on non-friends
    @ExceptionHandler(NotFriendsException.class)
    public ResponseEntity<Map<String, Object>> handleNotFriends(NotFriendsException ex) {
        return ResponseEntity.badRequest().body(body(HttpStatus.BAD_REQUEST, ex.getMessage()));
    }

    // ════════════════════════════════════════════════════════════════════════
    // MESSAGE EXCEPTIONS
    // ════════════════════════════════════════════════════════════════════════

    // 400 — Messaging self
    @ExceptionHandler(SelfMessageException.class)
    public ResponseEntity<Map<String, Object>> handleSelfMessage(SelfMessageException ex) {
        return ResponseEntity.badRequest().body(body(HttpStatus.BAD_REQUEST, ex.getMessage()));
    }

    // 400 — Empty message text
    @ExceptionHandler(EmptyMessageException.class)
    public ResponseEntity<Map<String, Object>> handleEmptyMessage(EmptyMessageException ex) {
        return ResponseEntity.badRequest().body(body(HttpStatus.BAD_REQUEST, ex.getMessage()));
    }

    // 400 — Message exceeds max length
    @ExceptionHandler(MessageTooLongException.class)
    public ResponseEntity<Map<String, Object>> handleMessageTooLong(MessageTooLongException ex) {
        return ResponseEntity.badRequest().body(body(HttpStatus.BAD_REQUEST, ex.getMessage()));
    }

    // ════════════════════════════════════════════════════════════════════════
    // FALLBACK — replaces teammate's generic Exception handler
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Handles all unexpected errors.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneral(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(body(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong: " + ex.getMessage()));
    }
}