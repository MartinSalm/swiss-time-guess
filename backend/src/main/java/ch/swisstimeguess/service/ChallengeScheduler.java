package ch.swisstimeguess.service;

import ch.swisstimeguess.repository.ChallengeRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;

@Service
public class ChallengeScheduler {

	private final ChallengeRepository challengeRepository;
	private final Clock clock;
	private final int daysAhead;

	public ChallengeScheduler(ChallengeRepository challengeRepository, Clock clock,
			@Value("${challenge.days-ahead}") int daysAhead) {
		this.challengeRepository = challengeRepository;
		this.clock = clock;
		this.daysAhead = daysAhead;
	}

	public void scheduleUpcoming() {
		LocalDate today = LocalDate.now(clock);
		for (int dayOffset = 0; dayOffset <= daysAhead; dayOffset++) {
			LocalDate date = today.plusDays(dayOffset);
			challengeRepository.createIfMissing(date);
			if (!challengeRepository.existsOn(date)) {
				throw new IllegalStateException("No place with a complete set of photos for " + date);
			}
		}
	}

}
