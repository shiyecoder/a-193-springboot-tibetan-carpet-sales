package com.carpet.controller;

import com.carpet.common.Result;
import com.carpet.entity.Product;
import com.carpet.entity.User;
import com.carpet.mapper.UserMapper;
import com.carpet.service.ProductService;
import com.carpet.service.impl.UserServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 商品控制器
 */
@RestController
@RequestMapping("/api/product")
public class ProductController {

    @Autowired
    private ProductService productService;
    @Autowired
    private UserMapper userMapper;

    /** 商品列表（分页、筛选、排序）；商家自动过滤为只看自己的商品 */
    @GetMapping("/list")
    public Result<?> getProductList(@RequestParam(defaultValue = "") String keyword,
                                    @RequestParam(required = false) Long categoryId,
                                    @RequestParam(required = false) String origin,
                                    @RequestParam(required = false) Integer status,
                                    @RequestParam(defaultValue = "") String sortField,
                                    @RequestParam(defaultValue = "") String sortOrder,
                                    @RequestParam(defaultValue = "1") int pageNum,
                                    @RequestParam(defaultValue = "12") int pageSize,
                                    @RequestParam(required = false) Boolean mine,
                                    @RequestHeader(value = "Authorization", required = false) String token) {
        // 构建排序参数
        String orderBy = "newest";
        if ("price".equals(sortField) && "asc".equals(sortOrder)) orderBy = "price_asc";
        else if ("price".equals(sortField) && "desc".equals(sortOrder)) orderBy = "price_desc";
        else if ("sales_count".equals(sortField)) orderBy = "sales";
        else if ("create_time".equals(sortField)) orderBy = "newest";

        // 商家自动过滤：当 mine=true 或 当前登录用户是商家时仅返回本人商品
        Long merchantId = null;
        if (token != null && !token.isEmpty()) {
            Long uid = UserServiceImpl.getUserIdByToken(token);
            if (uid != null) {
                User u = userMapper.findById(uid);
                if (u != null && Integer.valueOf(1).equals(u.getRole())) {
                    merchantId = uid;
                }
            }
        }
        return productService.getProductPage(keyword, categoryId, merchantId, status, orderBy, pageNum, pageSize);
    }

    /** 前台商品列表（不按商家过滤，所有用户可看全部上架商品） */
    @GetMapping("/public-list")
    public Result<?> getPublicProductList(@RequestParam(defaultValue = "") String keyword,
                                           @RequestParam(required = false) Long categoryId,
                                           @RequestParam(required = false) String origin,
                                           @RequestParam(required = false) Integer status,
                                           @RequestParam(defaultValue = "") String sortField,
                                           @RequestParam(defaultValue = "") String sortOrder,
                                           @RequestParam(defaultValue = "1") int pageNum,
                                           @RequestParam(defaultValue = "12") int pageSize) {
        String orderBy = "newest";
        if ("price".equals(sortField) && "asc".equals(sortOrder)) orderBy = "price_asc";
        else if ("price".equals(sortField) && "desc".equals(sortOrder)) orderBy = "price_desc";
        else if ("sales_count".equals(sortField)) orderBy = "sales";
        else if ("create_time".equals(sortField)) orderBy = "newest";
        return productService.getProductPage(keyword, categoryId, null, status, orderBy, pageNum, pageSize);
    }

    /** 商品详情 */
    @GetMapping("/{id}")
    public Result<?> getProduct(@PathVariable Long id) {
        return productService.getProduct(id);
    }

    /** 添加商品（商家自动绑定 merchant_id） */
    @PostMapping("/add")
    public Result<?> addProduct(@RequestBody Product product,
                                 @RequestHeader(value = "Authorization", required = false) String token) {
        if (token != null && !token.isEmpty()) {
            Long uid = UserServiceImpl.getUserIdByToken(token);
            if (uid != null) {
                User u = userMapper.findById(uid);
                if (u != null && Integer.valueOf(1).equals(u.getRole())) {
                    product.setMerchantId(uid);
                }
            }
        }
        return productService.addProduct(product);
    }

    /** 更新商品 */
    @PutMapping("/update")
    public Result<?> updateProduct(@RequestBody Product product) {
        return productService.updateProduct(product);
    }

    /** 删除商品 */
    @DeleteMapping("/{id}")
    public Result<?> deleteProduct(@PathVariable Long id) {
        return productService.deleteProduct(id);
    }
}
