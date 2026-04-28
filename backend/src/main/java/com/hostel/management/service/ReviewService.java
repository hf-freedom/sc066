package com.hostel.management.service;

import com.hostel.management.dto.ReviewRequest;
import com.hostel.management.entity.Booking;
import com.hostel.management.entity.House;
import com.hostel.management.entity.Review;
import com.hostel.management.enums.HouseStatus;
import com.hostel.management.store.MemoryStore;
import com.hostel.management.utils.IdGenerator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ReviewService {

    @Autowired
    private MemoryStore memoryStore;

    @Autowired
    private BookingService bookingService;

    @Autowired
    private HouseService houseService;

    @Value("${app.bad-review-threshold:2.0}")
    private BigDecimal badReviewThreshold;

    @Value("${app.bad-review-count-threshold:3}")
    private Integer badReviewCountThreshold;

    public Review createReview(ReviewRequest request) {
        Booking booking = bookingService.getBookingById(request.getBookingId());
        if (booking == null) {
            throw new RuntimeException("预订不存在");
        }

        if (request.getRating() == null ||
                request.getRating().compareTo(BigDecimal.ONE) < 0 ||
                request.getRating().compareTo(new BigDecimal("5")) > 0) {
            throw new RuntimeException("评分必须在1-5星之间");
        }

        Review review = new Review();
        review.setId(IdGenerator.generateId());
        review.setBookingId(request.getBookingId());
        review.setHouseId(booking.getHouseId());
        review.setGuestName(request.getGuestName());
        review.setRating(request.getRating());
        review.setContent(request.getContent());
        review.setCreatedAt(LocalDateTime.now());

        memoryStore.getReviews().put(review.getId(), review);

        if (isBadReview(request.getRating())) {
            houseService.incrementBadReview(booking.getHouseId());
            checkHouseForSuspension(booking.getHouseId());
            log.warn("收到差评: reviewId={}, houseId={}, rating={}",
                    review.getId(), booking.getHouseId(), request.getRating());
        }

        log.info("创建评价成功: id={}, bookingId={}, rating={}",
                review.getId(), request.getBookingId(), request.getRating());

        return review;
    }

    public Review getReviewById(String id) {
        return memoryStore.getReviews().get(id);
    }

    public List<Review> getAllReviews() {
        return new ArrayList<>(memoryStore.getReviews().values());
    }

    public List<Review> getReviewsByHouse(String houseId) {
        return memoryStore.getReviews().values().stream()
                .filter(r -> houseId.equals(r.getHouseId()))
                .collect(Collectors.toList());
    }

    public List<Review> getReviewsByBooking(String bookingId) {
        return memoryStore.getReviews().values().stream()
                .filter(r -> bookingId.equals(r.getBookingId()))
                .collect(Collectors.toList());
    }

    public List<Review> getBadReviews() {
        return memoryStore.getReviews().values().stream()
                .filter(r -> isBadReview(r.getRating()))
                .collect(Collectors.toList());
    }

    public List<Review> getBadReviewsByHouse(String houseId) {
        return memoryStore.getReviews().values().stream()
                .filter(r -> houseId.equals(r.getHouseId()))
                .filter(r -> isBadReview(r.getRating()))
                .collect(Collectors.toList());
    }

    public boolean isBadReview(BigDecimal rating) {
        return rating.compareTo(badReviewThreshold) <= 0;
    }

    private void checkHouseForSuspension(String houseId) {
        House house = houseService.getHouseById(houseId);
        if (house == null) {
            return;
        }

        if (house.getBadReviewCount() >= badReviewCountThreshold &&
                house.getStatus() != HouseStatus.SUSPENDED) {
            houseService.updateHouseStatus(houseId, HouseStatus.SUSPENDED);
            log.warn("房源因差评数量过多被暂停售卖: houseId={}, badReviewCount={}",
                    houseId, house.getBadReviewCount());
        }
    }

    public void reinstateHouse(String houseId, String operator) {
        House house = houseService.getHouseById(houseId);
        if (house == null) {
            throw new RuntimeException("房源不存在");
        }

        if (house.getStatus() != HouseStatus.SUSPENDED) {
            throw new RuntimeException("房源不是暂停状态");
        }

        houseService.resetBadReviewCount(houseId);
        houseService.updateHouseStatus(houseId, HouseStatus.AVAILABLE);

        log.info("房源恢复售卖: houseId={}, operator={}", houseId, operator);
    }

    public List<House> getSuspendedHouses() {
        return houseService.getSuspendedHouses();
    }
}
