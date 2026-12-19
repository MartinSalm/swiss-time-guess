package ch.swisstimeguess.controller;

import ch.swisstimeguess.dto.PlaceResponse;
import ch.swisstimeguess.repository.PlaceRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/places")
public class PlaceController {

	private final PlaceRepository placeRepository;

	public PlaceController(PlaceRepository placeRepository) {
		this.placeRepository = placeRepository;
	}

	@GetMapping
	public List<PlaceResponse> findAll() {
		return placeRepository.findAll().stream().map(PlaceResponse::of).toList();
	}

}
