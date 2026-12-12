package com.pablosena.senafridge.service;

import com.pablosena.senafridge.domain.exception.FoodNotFoundException;
import com.pablosena.senafridge.domain.model.Food;
import com.pablosena.senafridge.domain.vo.ExpirationDate;
import com.pablosena.senafridge.domain.vo.FoodName;
import com.pablosena.senafridge.domain.vo.Quantity;
import com.pablosena.senafridge.repository.FoodRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class FoodService {
    private final FoodRepository foodRepository;

    public FoodService(FoodRepository foodRepository) {
        this.foodRepository = foodRepository;
    }

    public List<Food> findAll() {
        return foodRepository.findAllByOrderByExpirationDateValueAsc();
    }

    @Transactional
    public Food create(FoodName name, Quantity quantity, ExpirationDate expirationDate) {
        Food food = Food.create(
                name,
                quantity,
                expirationDate
        );

        return foodRepository.save(food);
    }

    @Transactional
    public void deleteById(Long id) {
        Food food = foodRepository.findById(id)
                .orElseThrow(() -> new FoodNotFoundException(id));

        foodRepository.delete(food);
    }
}
