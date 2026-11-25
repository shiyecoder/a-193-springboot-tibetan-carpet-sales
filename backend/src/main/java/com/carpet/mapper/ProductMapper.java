package com.carpet.mapper;

import com.carpet.entity.Product;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 商品Mapper接口
 */
public interface ProductMapper {
    /** 根据ID查询 */
    Product findById(@Param("id") Long id);
    /** 插入商品 */
    int insert(Product product);
    /** 更新商品 */
    int update(Product product);
    /** 删除商品 */
    int deleteById(@Param("id") Long id);
    /** 分页查询（支持多条件筛选） */
    List<Product> findPage(@Param("keyword") String keyword, @Param("categoryId") Long categoryId,
                           @Param("merchantId") Long merchantId, @Param("status") Integer status,
                           @Param("orderBy") String orderBy,
                           @Param("offset") int offset, @Param("pageSize") int pageSize);
    /** 查询总数 */
    long countTotal(@Param("keyword") String keyword, @Param("categoryId") Long categoryId,
                    @Param("merchantId") Long merchantId, @Param("status") Integer status);
    /** 更新库存 */
    int updateStock(@Param("id") Long id, @Param("quantity") int quantity);
    /** 增加销量 */
    int addSales(@Param("id") Long id, @Param("quantity") int quantity);
    /** 各分类销量统计 */
    List<Map<String, Object>> countSalesByCategory(@Param("merchantId") Long merchantId);
    /** 热销TOP10 */
    List<Map<String, Object>> findTopSales(@Param("limit") int limit, @Param("merchantId") Long merchantId);
    /** 各产地销售额 */
    List<Map<String, Object>> countSalesByOrigin(@Param("merchantId") Long merchantId);
}
