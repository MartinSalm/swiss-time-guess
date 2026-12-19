package ch.swisstimeguess.dto;

import ch.swisstimeguess.model.Place;

public record PlaceResponse(int id, String name) {

	public static PlaceResponse of(Place place) {
		return new PlaceResponse(place.id(), place.name());
	}

}
