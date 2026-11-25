package com.carpet.service.impl;

import com.carpet.common.PageResult;
import com.carpet.common.Result;
import com.carpet.entity.Product;
import com.carpet.mapper.ProductMapper;
import com.carpet.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 商品服务实现类
 */
@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductMapper productMapper;

    @Override
    public Result<Product> getProduct(Long id) {
        Product product = productMapper.findById(id);
        if (product == null) {
            return Result.error("商品不存在");
        }
        return Result.success(product);
    }

    @Override
    public Result<?> addProduct(Product product) {
        if (product.getStatus() == null) {
            product.setStatus(1);
        }
        if (product.getSales() == null) {
            product.setSales(0);
        }
        productMapper.insert(product);
        return Result.success("商品添加成功");
    }

    @Override
    public Result<?> updateProduct(Product product) {
        productMapper.update(product);
        return Result.success("商品更新成功");
    }

    @Override
    public Result<?> deleteProduct(Long id) {
        productMapper.deleteById(id);
        return Result.success("商品删除成功");
    }

    @Override
    public Result<PageResult<Product>> getProductPage(String keyword, Long categoryId, Long merchantId,
                                                      Integer status, String orderBy, int pageNum, int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<Product> list = productMapper.findPage(keyword, categoryId, merchantId, status, orderBy, offset, pageSize);
        long total = productMapper.countTotal(keyword, categoryId, merchantId, status);
        return Result.success(new PageResult<>(total, list, pageNum, pageSize));
    }
}
