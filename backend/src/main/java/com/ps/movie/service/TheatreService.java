package com.ps.movie.service;

import com.ps.movie.dto.TheatreRequest;
import com.ps.movie.dto.TheatreResponse;
import com.ps.movie.entity.City;
import com.ps.movie.entity.Theatre;
import com.ps.movie.entity.TheatrePartner;
import com.ps.movie.exception.ResourceNotFoundException;
import com.ps.movie.repository.CityRepository;
import com.ps.movie.repository.TheatreRepository;
import com.ps.movie.repository.TheatrePartnerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TheatreService {

    private final TheatreRepository theatreRepository;
    private final TheatrePartnerRepository partnerRepository;
    private final CityRepository cityRepository;

    public List<TheatreResponse> getTheatresByCity(UUID cityId) {
        return theatreRepository.findByCityIdAndIsActiveTrue(cityId)
                .stream()
                .map(this::mapToTheatreResponse)
                .collect(Collectors.toList());
    }

    public List<TheatreResponse> getTheatresByPartner(UUID partnerId) {
        return theatreRepository.findByPartnerIdAndIsActiveTrue(partnerId)
                .stream()
                .map(this::mapToTheatreResponse)
                .collect(Collectors.toList());
    }

    public TheatreResponse getTheatreById(UUID id) {
        Theatre theatre = theatreRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Theatre not found"));
        return mapToTheatreResponse(theatre);
    }

    public List<TheatreResponse> getTheatresByCityAndMovie(UUID cityId, UUID movieId) {
        return theatreRepository.findTheatresByCityAndMovie(cityId, movieId)
                .stream()
                .map(this::mapToTheatreResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public TheatreResponse createTheatre(UUID partnerId, TheatreRequest request) {
        TheatrePartner partner = partnerRepository.findById(partnerId)
                .orElseThrow(() -> new ResourceNotFoundException("Partner not found"));

        City city = cityRepository.findById(request.getCityId())
                .orElseThrow(() -> new ResourceNotFoundException("City not found"));

        Theatre theatre = Theatre.builder()
                .partner(partner)
                .city(city)
                .name(request.getName())
                .address(request.getAddress())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .contactPhone(request.getContactPhone())
                .totalScreens(request.getTotalScreens())
                .build();

        theatre = theatreRepository.save(theatre);
        return mapToTheatreResponse(theatre);
    }

    @Transactional
    public TheatreResponse updateTheatre(UUID id, TheatreRequest request) {
        Theatre theatre = theatreRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Theatre not found"));

        City city = cityRepository.findById(request.getCityId())
                .orElseThrow(() -> new ResourceNotFoundException("City not found"));

        theatre.setName(request.getName());
        theatre.setCity(city);
        theatre.setAddress(request.getAddress());
        theatre.setLatitude(request.getLatitude());
        theatre.setLongitude(request.getLongitude());
        theatre.setContactPhone(request.getContactPhone());
        theatre.setTotalScreens(request.getTotalScreens());

        theatre = theatreRepository.save(theatre);
        return mapToTheatreResponse(theatre);
    }

    @Transactional
    public void deleteTheatre(UUID id) {
        Theatre theatre = theatreRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Theatre not found"));
        theatre.setIsActive(false);
        theatreRepository.save(theatre);
    }

    private TheatreResponse mapToTheatreResponse(Theatre theatre) {
        return TheatreResponse.builder()
                .id(theatre.getId().toString())
                .partnerId(theatre.getPartner().getId().toString())
                .cityName(theatre.getCity().getName())
                .name(theatre.getName())
                .address(theatre.getAddress())
                .latitude(theatre.getLatitude())
                .longitude(theatre.getLongitude())
                .contactPhone(theatre.getContactPhone())
                .totalScreens(theatre.getTotalScreens())
                .build();
    }
}
