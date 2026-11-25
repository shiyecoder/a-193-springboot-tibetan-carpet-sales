package com.carpet.service;

import com.carpet.common.PageResult;
import com.carpet.common.Result;
import com.carpet.entity.Product;

/**
 * 商品服务接口
 */
public interface ProductService {
    /** 获取商品详情 */
    Result<Product> getProduct(Long id);
    /** 添加商品 */
    Result<?> addProduct(Product product);
    /** 更新商品 */
    Result<?> updateProduct(Product product);
    /** 删除商品 */
    Result<?> deleteProduct(Long id);
    /** 分页查询商品 */
    Result<PageResult<Product>> getProductPage(String keyword, Long categoryId, Long merchantId,
                                               Integer status, String orderBy, int pageNum, int pageSize);
}
