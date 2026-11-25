package com.carpet.controller;

import com.carpet.common.Result;
import com.carpet.entity.Review;
import com.carpet.mapper.UserMapper;
import com.carpet.service.ReviewService;
import com.carpet.service.impl.UserServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 评价控制器
 */
@RestController
@RequestMapping("/api/review")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;
    @Autowired
    private UserMapper userMapper;

    /** 发表评价 */
    @PostMapping("/add")
    public Result<?> addReview(@RequestBody Review review,
                                @RequestHeader(value = "Authorization", required = false) String token) {
        Long userId = UserServiceImpl.getUserIdByToken(token);
        if (userId == null) return Result.error("未登录");
        review.setUserId(userId);
        return reviewService.addReview(review);
    }

    /** 商品评价列表 */
    @GetMapping("/product/{productId}")
    public Result<?> getProductReviews(@PathVariable Long productId,
                                       @RequestParam(defaultValue = "1") int pageNum,
                                       @RequestParam(defaultValue = "10") int pageSize) {
        return reviewService.getProductReviews(productId, pageNum, pageSize);
    }

    /** 评价列表（管理后台，商家只看自己商品） */
    @GetMapping("/list")
    public Result<?> getReviewList(@RequestParam(defaultValue = "") String keyword,
                                   @RequestParam(required = false) Integer rating,
                                   @RequestParam(defaultValue = "1") int pageNum,
                                   @RequestParam(defaultValue = "10") int pageSize,
                                   @RequestHeader(value = "Authorization", required = false) String token) {
        Long userId = UserServiceImpl.getUserIdByToken(token);
        Long merchantId = null;
        if (userId != null) {
            // 若当前是商家，仅显示其商品的评价
            com.carpet.entity.User u = userMapper.findById(userId);
            if (u != null && u.getRole() != null && u.getRole() == 1) {
                merchantId = userId;
            }
        }
        return reviewService.getReviewPage(keyword, merchantId, pageNum, pageSize);
    }

    /** 删除评价（商家：仅可删除自己商品的评价；管理员：可删任意） */
    @DeleteMapping("/{id}")
    public Result<?> deleteReview(@PathVariable Long id,
                                  @RequestHeader(value = "Authorization", required = false) String token) {
        Long userId = UserServiceImpl.getUserIdByToken(token);
        return reviewService.deleteReviewWithCheck(id, userId);
    }
}
