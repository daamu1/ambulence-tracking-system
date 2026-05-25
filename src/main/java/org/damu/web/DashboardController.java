package org.damu.web;

import org.damu.trip.dto.TripResponse;
import org.damu.trip.repository.TripRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class DashboardController {
    private final TripRepository tripRepository;

    public DashboardController(TripRepository tripRepository) {
        this.tripRepository = tripRepository;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        List<TripResponse> trips = tripRepository.findRecent(100).stream()
                .map(TripResponse::from)
                .toList();
        model.addAttribute("trips", trips);
        return "dashboard";
    }
}
