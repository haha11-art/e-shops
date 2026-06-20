package com.ecommerce.service;

import com.ecommerce.common.Result;
import com.ecommerce.entity.Category;
import com.ecommerce.entity.Product;
import com.ecommerce.repository.CategoryRepository;
import com.ecommerce.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 商品服务 - 商品展示、搜索、分类管理
 */
@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    /**
     * 获取商品列表（分页）
     */
    public Result<?> getProductList(int page, int size, Long categoryId, String sortBy) {
        Sort sort = getSort(sortBy);
        PageRequest pageRequest = PageRequest.of(page, size, sort);

        Page<Product> productPage;
        if (categoryId != null) {
            productPage = productRepository.findByCategoryIdAndStatus(categoryId, "ON_SALE", pageRequest);
        } else {
            productPage = productRepository.findByStatus("ON_SALE", pageRequest);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("products", productPage.getContent());
        data.put("totalPages", productPage.getTotalPages());
        data.put("totalElements", productPage.getTotalElements());
        data.put("currentPage", page);
        return Result.success(data);
    }

    /**
     * 搜索商品
     */
    public Result<?> searchProducts(String keyword, int page, int size, String sortBy) {
        Sort sort = getSort(sortBy);
        PageRequest pageRequest = PageRequest.of(page, size, sort);
        Page<Product> productPage = productRepository.searchByKeyword(keyword, pageRequest);

        Map<String, Object> data = new HashMap<>();
        data.put("products", productPage.getContent());
        data.put("totalPages", productPage.getTotalPages());
        data.put("totalElements", productPage.getTotalElements());
        data.put("currentPage", page);
        data.put("keyword", keyword);
        return Result.success(data);
    }

    /**
     * 获取商品详情
     */
    public Result<?> getProductDetail(Long productId) {
        Product product = productRepository.findById(productId).orElse(null);
        if (product == null || !"ON_SALE".equals(product.getStatus())) {
            return Result.error("商品不存在或已下架");
        }
        return Result.success(product);
    }

    /**
     * 获取热销商品
     */
    public Result<?> getHotProducts() {
        List<Product> products = productRepository.findTop10ByStatusOrderBySalesCountDesc("ON_SALE");
        return Result.success(products);
    }

    /**
     * 获取所有分类
     */
    public Result<?> getCategories() {
        List<Category> topCategories = categoryRepository.findByParentIdIsNullOrderBySortOrderAsc();
        return Result.success(topCategories);
    }

    /**
     * 获取子分类
     */
    public Result<?> getSubCategories(Long parentId) {
        List<Category> subCategories = categoryRepository.findByParentIdOrderBySortOrderAsc(parentId);
        return Result.success(subCategories);
    }

    // ==================== 商品增删改查接口 ====================

    /**
     * 添加商品
     */
    public Result<?> addProduct(Product product) {
        if (product.getName() == null || product.getName().trim().isEmpty()) {
            return Result.error(400, "商品名称不能为空");
        }
        if (product.getPrice() == null) {
            return Result.error(400, "商品价格不能为空");
        }
        product.setCreateTime(LocalDateTime.now());
        product.setUpdateTime(LocalDateTime.now());
        if (product.getStatus() == null) {
            product.setStatus("ON_SALE");
        }
        if (product.getStock() == null) {
            product.setStock(0);
        }
        if (product.getSalesCount() == null) {
            product.setSalesCount(0);
        }
        Product saved = productRepository.save(product);
        return Result.success("商品添加成功", saved);
    }

    /**
     * 删除商品（逻辑删除-下架）
     */
    public Result<?> deleteProduct(Long id) {
        Product product = productRepository.findById(id).orElse(null);
        if (product == null) {
            return Result.error(404, "商品不存在");
        }
        product.setStatus("OFF_SHELF");
        product.setUpdateTime(LocalDateTime.now());
        productRepository.save(product);
        return Result.success("商品删除成功", null);
    }

    /**
     * 更新商品
     */
    public Result<?> updateProduct(Long id, Product productUpdate) {
        Product product = productRepository.findById(id).orElse(null);
        if (product == null) {
            return Result.error(404, "商品不存在");
        }
        if (productUpdate.getName() != null) product.setName(productUpdate.getName());
        if (productUpdate.getDescription() != null) product.setDescription(productUpdate.getDescription());
        if (productUpdate.getPrice() != null) product.setPrice(productUpdate.getPrice());
        if (productUpdate.getOriginalPrice() != null) product.setOriginalPrice(productUpdate.getOriginalPrice());
        if (productUpdate.getStock() != null) product.setStock(productUpdate.getStock());
        if (productUpdate.getImageUrl() != null) product.setImageUrl(productUpdate.getImageUrl());
        if (productUpdate.getImages() != null) product.setImages(productUpdate.getImages());
        if (productUpdate.getBrand() != null) product.setBrand(productUpdate.getBrand());
        if (productUpdate.getStatus() != null) product.setStatus(productUpdate.getStatus());
        product.setUpdateTime(LocalDateTime.now());
        Product saved = productRepository.save(product);
        return Result.success("商品更新成功", saved);
    }

    /**
     * 查询商品（支持条件查询 + 分页）
     */
    public Result<?> queryProducts(String keyword, Long categoryId, String status, int page, int size) {
        Sort sort = Sort.by(Sort.Direction.DESC, "createTime");
        PageRequest pageRequest = PageRequest.of(page, size, sort);

        Page<Product> productPage;
        if (keyword != null && !keyword.trim().isEmpty()) {
            productPage = productRepository.searchByKeyword(keyword, pageRequest);
        } else if (categoryId != null && status != null) {
            productPage = productRepository.findByCategoryIdAndStatus(categoryId, status, pageRequest);
        } else if (status != null) {
            productPage = productRepository.findByStatus(status, pageRequest);
        } else {
            productPage = productRepository.findAll(pageRequest);
        }

        return Result.success(
                productPage.getContent(),
                page,
                size,
                productPage.getTotalElements(),
                productPage.getTotalPages()
        );
    }

    // ==================== 排序方式 ====================

    private Sort getSort(String sortBy) {
        return switch (sortBy) {
            case "price_asc" -> Sort.by(Sort.Direction.ASC, "price");
            case "price_desc" -> Sort.by(Sort.Direction.DESC, "price");
            case "sales" -> Sort.by(Sort.Direction.DESC, "salesCount");
            default -> Sort.by(Sort.Direction.DESC, "createTime");
        };
    }
}
