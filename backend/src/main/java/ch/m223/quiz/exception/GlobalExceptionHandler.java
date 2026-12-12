package ch.m223.quiz.exception;

import ch.m223.quiz.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(QuestionNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleQuestionNotFound(QuestionNotFoundException exception) {
        return new ErrorResponse(404, exception.getMessage(), Map.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleValidation(MethodArgumentNotValidException exception) {
        Map<String, String> errors = new HashMap<>();
        for (FieldError error : exception.getBindingResult().getFieldErrors()) {
            errors.put(error.getField(), error.getDefaultMessage());
        }
        return new ErrorResponse(400, "Die Eingaben sind ungültig.", errors);
    }

    @ExceptionHandler(InvalidQuestionException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleInvalidQuestion(InvalidQuestionException exception) {
        return new ErrorResponse(400, "Die Eingaben sind ungültig.",
                Map.of(exception.getField(), exception.getMessage()));
    }
    
    @ExceptionHandler(UsernameTakenException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse handleUsernameTaken(UsernameTakenException exception) {
        return new ErrorResponse(409, exception.getMessage(), Map.of());
    }

    @ExceptionHandler(BadCredentialsException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ErrorResponse handleBadCredentials(BadCredentialsException exception) {
        return new ErrorResponse(401, exception.getMessage(), Map.of());
    }

    @ExceptionHandler(QuestionChangedException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse handleQuestionChanged(
            QuestionChangedException exception) {

        return new ErrorResponse(
                409,
                exception.getMessage(),
                Map.of()
        );
    }

    @ExceptionHandler(QuestionInUseException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse handleQuestionInUse(
            QuestionInUseException exception) {
        return new ErrorResponse(
                409,
                exception.getMessage(),
                Map.of()
        );
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse handleOptimisticLocking(
            ObjectOptimisticLockingFailureException exception) {

        return new ErrorResponse(
                409,
                "Die Frage wurde inzwischen von jemand anderem geändert. Lade sie neu und versuche es nochmals.",
                Map.of()
        );
    }
    @ExceptionHandler(GameNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleGameNotFound(
            GameNotFoundException exception) {

        return new ErrorResponse(
                404,
                exception.getMessage(),
                Map.of()
        );
    }
}
