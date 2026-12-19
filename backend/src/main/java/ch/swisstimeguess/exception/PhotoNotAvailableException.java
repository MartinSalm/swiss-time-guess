package ch.swisstimeguess.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.UUID;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class PhotoNotAvailableException extends RuntimeException {

	public PhotoNotAvailableException(UUID gameId, int position) {
		super("No photo " + position + " revealed in game " + gameId);
	}

}
