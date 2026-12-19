package ch.swisstimeguess.job;

import ch.swisstimeguess.service.ChallengeScheduler;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("schedule-challenges")
class ScheduleChallengesJob implements ApplicationRunner {

	private final ChallengeScheduler challengeScheduler;

	ScheduleChallengesJob(ChallengeScheduler challengeScheduler) {
		this.challengeScheduler = challengeScheduler;
	}

	@Override
	public void run(ApplicationArguments arguments) {
		challengeScheduler.scheduleUpcoming();
	}

}
