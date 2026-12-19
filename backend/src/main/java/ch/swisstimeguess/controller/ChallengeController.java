package ch.swisstimeguess.controller;

import ch.swisstimeguess.dto.ChallengeResponse;
import ch.swisstimeguess.model.LeaderboardEntry;
import ch.swisstimeguess.repository.LeaderboardRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/challenges")
public class ChallengeController {

	private static final int LEADERBOARD_SIZE = 20;

	private final LeaderboardRepository leaderboardRepository;
	private final Clock clock;

	public ChallengeController(LeaderboardRepository leaderboardRepository, Clock clock) {
		this.leaderboardRepository = leaderboardRepository;
		this.clock = clock;
	}

	@GetMapping("/today")
	public ChallengeResponse today() {
		return new ChallengeResponse(LocalDate.now(clock));
	}

	@GetMapping("/{date}/leaderboard")
	public List<LeaderboardEntry> leaderboard(@PathVariable LocalDate date) {
		return leaderboardRepository.findBest(date, LEADERBOARD_SIZE);
	}

}
