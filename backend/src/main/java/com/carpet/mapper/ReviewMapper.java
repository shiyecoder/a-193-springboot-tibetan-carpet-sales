package com.carpet.mapper;

import com.carpet.entity.Review;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 评价Mapper接口
 */
public interface ReviewMapper {
    /** 根据商品ID分页查询评价 */
    List<Review> findByProductId(@Param("productId") Long productId,
                                 @Param("offset") int offset, @Param("pageSize") int pageSize);
    /** 根据商品ID查询评价总数 */
    long countByProductId(@Param("productId") Long productId);
    /** 根据ID查询评价（含商品商家信息） */
    Review findById(@Param("id") Long id);
    /** 插入评价 */
    int insert(Review review);
    /** 更新商家回复 */
    int updateReply(@Param("id") Long id, @Param("reply") String reply);
    /** 删除评价 */
    int deleteById(@Param("id") Long id);
    /** 分页查询所有评价（管理后台，可按商家ID过滤） */
    List<Review> findPage(@Param("keyword") String keyword,
                          @Param("merchantId") Long merchantId,
                          @Param("offset") int offset, @Param("pageSize") int pageSize);
    /** 查询总数 */
    long countTotal(@Param("keyword") String keyword,
                    @Param("merchantId") Long merchantId);
    /** 评分分布统计（按评分） */
    List<Map<String, Object>> countByRating();
    /** 各商家平均评分及评价数 */
    List<Map<String, Object>> avgRatingByMerchant();
}
