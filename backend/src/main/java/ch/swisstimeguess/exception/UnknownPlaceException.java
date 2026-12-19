package ch.swisstimeguess.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class UnknownPlaceException extends RuntimeException {

	public UnknownPlaceException(int placeId) {
		super("Unknown place: " + placeId);
	}

}
