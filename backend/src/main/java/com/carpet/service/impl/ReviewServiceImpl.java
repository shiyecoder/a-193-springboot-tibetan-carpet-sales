package com.carpet.service.impl;

import com.carpet.common.PageResult;
import com.carpet.common.Result;
import com.carpet.entity.Review;
import com.carpet.entity.User;
import com.carpet.mapper.ReviewMapper;
import com.carpet.mapper.UserMapper;
import com.carpet.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 评价服务实现类
 */
@Service
public class ReviewServiceImpl implements ReviewService {

    @Autowired
    private ReviewMapper reviewMapper;
    @Autowired
    private UserMapper userMapper;

    @Override
    public Result<?> addReview(Review review) {
        reviewMapper.insert(review);
        return Result.success("评价成功");
    }

    @Override
    public Result<PageResult<Review>> getProductReviews(Long productId, int pageNum, int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<Review> list = reviewMapper.findByProductId(productId, offset, pageSize);
        long total = reviewMapper.countByProductId(productId);
        return Result.success(new PageResult<>(total, list, pageNum, pageSize));
    }

    @Override
    public Result<?> replyReview(Long id, String reply) {
        reviewMapper.updateReply(id, reply);
        return Result.success("回复成功");
    }

    @Override
    public Result<?> deleteReview(Long id) {
        reviewMapper.deleteById(id);
        return Result.success("评价已删除");
    }

    @Override
    public Result<?> deleteReviewWithCheck(Long id, Long currentUserId) {
        if (currentUserId == null) {
            return Result.error("未登录");
        }
        User user = userMapper.findById(currentUserId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        Review review = reviewMapper.findById(id);
        if (review == null) {
            return Result.error("评价不存在");
        }
        // 管理员可删除任意；商家只能删除自己商品的评价
        if (user.getRole() == null || (user.getRole() != 0 && user.getRole() != 1)) {
            return Result.error("无权限");
        }
        if (user.getRole() == 1) {
            // 商家校验：商品 merchant_id 必须等于当前用户ID
            if (review.getMerchantId() == null || !review.getMerchantId().equals(currentUserId)) {
                return Result.error("无权删除他人商品的评价");
            }
        }
        reviewMapper.deleteById(id);
        return Result.success("评价已删除");
    }

    @Override
    public Result<PageResult<Review>> getReviewPage(String keyword, Long merchantId, int pageNum, int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<Review> list = reviewMapper.findPage(keyword, merchantId, offset, pageSize);
        long total = reviewMapper.countTotal(keyword, merchantId);
        return Result.success(new PageResult<>(total, list, pageNum, pageSize));
    }

    @Override
    public Result<PageResult<Review>> getReviewPage(String keyword, int pageNum, int pageSize) {
        return getReviewPage(keyword, null, pageNum, pageSize);
    }
}
