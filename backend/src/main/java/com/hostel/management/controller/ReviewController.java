package com.hostel.management.controller;

import com.hostel.management.dto.ApiResponse;
import com.hostel.management.dto.ReviewRequest;
import com.hostel.management.entity.House;
import com.hostel.management.entity.Review;
import com.hostel.management.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@CrossOrigin(origins = "*")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    @PostMapping
    public ApiResponse<Review> createReview(@RequestBody ReviewRequest request) {
        try {
            Review review = reviewService.createReview(request);
            return ApiResponse.success("评价成功", review);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ApiResponse<Review> getReviewById(@PathVariable String id) {
        Review review = reviewService.getReviewById(id);
        if (review == null) {
            return ApiResponse.error(404, "评价不存在");
        }
        return ApiResponse.success(review);
    }

    @GetMapping
    public ApiResponse<List<Review>> getAllReviews() {
        List<Review> reviews = reviewService.getAllReviews();
        return ApiResponse.success(reviews);
    }

    @GetMapping("/house/{houseId}")
    public ApiResponse<List<Review>> getReviewsByHouse(@PathVariable String houseId) {
        List<Review> reviews = reviewService.getReviewsByHouse(houseId);
        return ApiResponse.success(reviews);
    }

    @GetMapping("/booking/{bookingId}")
    public ApiResponse<List<Review>> getReviewsByBooking(@PathVariable String bookingId) {
        List<Review> reviews = reviewService.getReviewsByBooking(bookingId);
        return ApiResponse.success(reviews);
    }

    @GetMapping("/bad")
    public ApiResponse<List<Review>> getBadReviews() {
        List<Review> reviews = reviewService.getBadReviews();
        return ApiResponse.success(reviews);
    }

    @GetMapping("/bad/house/{houseId}")
    public ApiResponse<List<Review>> getBadReviewsByHouse(@PathVariable String houseId) {
        List<Review> reviews = reviewService.getBadReviewsByHouse(houseId);
        return ApiResponse.success(reviews);
    }

    @GetMapping("/suspended-houses")
    public ApiResponse<List<House>> getSuspendedHouses() {
        List<House> houses = reviewService.getSuspendedHouses();
        return ApiResponse.success(houses);
    }

    @PostMapping("/house/{houseId}/reinstate")
    public ApiResponse<Void> reinstateHouse(
            @PathVariable String houseId,
            @RequestParam(required = false) String operator) {
        try {
            reviewService.reinstateHouse(houseId, operator != null ? operator : "system");
            return ApiResponse.success("房源恢复售卖成功", null);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}
