package ch.swisstimeguess.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class GameRuleException extends RuntimeException {

	public GameRuleException(String message) {
		super(message);
	}

}
