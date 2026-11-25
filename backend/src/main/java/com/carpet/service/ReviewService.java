package com.carpet.service;

import com.carpet.common.PageResult;
import com.carpet.common.Result;
import com.carpet.entity.Review;

/**
 * 评价服务接口
 */
public interface ReviewService {
    /** 发表评价 */
    Result<?> addReview(Review review);
    /** 获取商品评价列表 */
    Result<PageResult<Review>> getProductReviews(Long productId, int pageNum, int pageSize);
    /** 商家回复评价 */
    Result<?> replyReview(Long id, String reply);
    /** 删除评价 */
    Result<?> deleteReview(Long id);
    /** 删除评价（带权限校验：商家只能删除自己商品的评价；管理员可删除任意） */
    Result<?> deleteReviewWithCheck(Long id, Long currentUserId);
    /** 分页查询所有评价（管理后台，可按商家ID过滤） */
    Result<PageResult<Review>> getReviewPage(String keyword, Long merchantId, int pageNum, int pageSize);
    /** 兼容旧签名 */
    Result<PageResult<Review>> getReviewPage(String keyword, int pageNum, int pageSize);
}
