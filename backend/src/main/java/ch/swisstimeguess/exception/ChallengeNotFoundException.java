package ch.swisstimeguess.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.time.LocalDate;

@ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
public class ChallengeNotFoundException extends RuntimeException {

	public ChallengeNotFoundException(LocalDate date) {
		super("No challenge scheduled for " + date);
	}

}
