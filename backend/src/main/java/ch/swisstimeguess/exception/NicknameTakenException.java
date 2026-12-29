package ch.swisstimeguess.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class NicknameTakenException extends RuntimeException {

	public NicknameTakenException(String nickname) {
		super(nickname + " is already on today's leaderboard");
	}

}
