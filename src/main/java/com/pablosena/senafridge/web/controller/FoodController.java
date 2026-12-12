package com.pablosena.senafridge.web.controller;

import com.pablosena.senafridge.domain.model.Food;
import com.pablosena.senafridge.domain.vo.ExpirationDate;
import com.pablosena.senafridge.domain.vo.FoodName;
import com.pablosena.senafridge.domain.vo.Quantity;
import com.pablosena.senafridge.service.FoodService;
import com.pablosena.senafridge.web.dto.CreateFoodRequest;
import com.pablosena.senafridge.web.dto.FoodResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/foods")
public class FoodController {
    private final FoodService foodService;

    public FoodController(FoodService foodService) {
        this.foodService = foodService;
    }

    @GetMapping
    public ResponseEntity<List<FoodResponse>> findAll() {
        List<FoodResponse> foods = foodService.findAll()
                .stream()
                .map(FoodResponse::from)
                .toList();

        return ResponseEntity.ok(foods);
    }

    @PostMapping
    public ResponseEntity<FoodResponse> create(
            @RequestBody CreateFoodRequest request,
            UriComponentsBuilder uriComponentsBuilder
    ) {
        Food created = foodService.create(
                new FoodName(request.name()),
                new Quantity(request.quantity()),
                new ExpirationDate(request.expirationDate())
        );

        URI location = uriComponentsBuilder
                .path("/api/v1/foods/{id}")
                .buildAndExpand(created.getId())
                .toUri();

        return ResponseEntity.created(location).body(FoodResponse.from(created));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        foodService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
