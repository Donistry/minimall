package com.minimall.service;

import com.minimall.dto.Result;
import com.minimall.entity.Product;
import com.minimall.mapper.ProductMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ProductService {

    @Autowired
    private ProductMapper productMapper;

    // 分类列表
    public Result<?> getCategories() {
        return Result.success(productMapper.findAllCategories());
    }

    // 商品列表（分页 + 搜索 + 筛选 + 排序）
    public Result<?> getProducts(String keyword, Long categoryId, Long shopId,
                                  Double minPrice, Double maxPrice, String sort,
                                  int page, int size) {
        int offset = (page - 1) * size;
        List<Product> products = productMapper.findProducts(
            keyword, categoryId, shopId, minPrice, maxPrice, sort, offset, size);
        int total = productMapper.countProducts(keyword, categoryId, shopId, minPrice, maxPrice);

        // 分页信息
        Map<String, Object> data = new HashMap<>();
        data.put("list", products);
        data.put("total", total);
        data.put("page", page);
        data.put("size", size);
        data.put("totalPages", (total + size - 1) / size);
        return Result.success(data);
    }

    // 商品详情
    public Result<?> getProduct(Long id) {
        Product product = productMapper.findById(id);
        if (product == null) {
            return Result.error("商品不存在或已下架");
        }
        // 加载图片列表
        product.setImages(productMapper.findImages(id));
        return Result.success(product);
    }
}
