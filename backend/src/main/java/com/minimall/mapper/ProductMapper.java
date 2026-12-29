package com.minimall.mapper;

import com.minimall.entity.Category;
import com.minimall.entity.Product;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ProductMapper {

    // ===== 分类 =====

    @Select("SELECT * FROM categories ORDER BY sort_order")
    List<Category> findAllCategories();

    // ===== 商品列表（分页 + 搜索 + 筛选 + 排序）=====
    // 用 <script> 写动态 SQL，条件可选
    @Select("""
        <script>
        SELECT p.*, s.name AS shop_name, c.name AS category_name
        FROM products p
        LEFT JOIN shops s ON p.shop_id = s.id
        LEFT JOIN categories c ON p.category_id = c.id
        WHERE p.status = 1
        <if test='keyword != null and keyword != ""'>
            AND (p.title LIKE CONCAT('%', #{keyword}, '%')
                 OR p.subtitle LIKE CONCAT('%', #{keyword}, '%'))
        </if>
        <if test='categoryId != null'>
            AND p.category_id = #{categoryId}
        </if>
        <if test='shopId != null'>
            AND p.shop_id = #{shopId}
        </if>
        <if test='minPrice != null'>
            AND p.price &gt;= #{minPrice}
        </if>
        <if test='maxPrice != null'>
            AND p.price &lt;= #{maxPrice}
        </if>
        <choose>
            <when test='sort == "price_asc"'>ORDER BY p.price ASC</when>
            <when test='sort == "price_desc"'>ORDER BY p.price DESC</when>
            <when test='sort == "sales"'>ORDER BY p.sales DESC</when>
            <otherwise>ORDER BY p.created_at DESC</otherwise>
        </choose>
        LIMIT #{offset}, #{limit}
        </script>
    """)
    List<Product> findProducts(@Param("keyword") String keyword,
                               @Param("categoryId") Long categoryId,
                               @Param("shopId") Long shopId,
                               @Param("minPrice") Double minPrice,
                               @Param("maxPrice") Double maxPrice,
                               @Param("sort") String sort,
                               @Param("offset") int offset,
                               @Param("limit") int limit);

    // 总数（用于分页）
    @Select("""
        <script>
        SELECT COUNT(*) FROM products p
        WHERE p.status = 1
        <if test='keyword != null and keyword != ""'>
            AND (p.title LIKE CONCAT('%', #{keyword}, '%')
                 OR p.subtitle LIKE CONCAT('%', #{keyword}, '%'))
        </if>
        <if test='categoryId != null'>AND p.category_id = #{categoryId}</if>
        <if test='shopId != null'>AND p.shop_id = #{shopId}</if>
        <if test='minPrice != null'>AND p.price &gt;= #{minPrice}</if>
        <if test='maxPrice != null'>AND p.price &lt;= #{maxPrice}</if>
        </script>
    """)
    int countProducts(@Param("keyword") String keyword,
                      @Param("categoryId") Long categoryId,
                      @Param("shopId") Long shopId,
                      @Param("minPrice") Double minPrice,
                      @Param("maxPrice") Double maxPrice);

    // ===== 商品详情 =====
    @Select("""
        SELECT p.*, s.name AS shop_name, c.name AS category_name
        FROM products p
        LEFT JOIN shops s ON p.shop_id = s.id
        LEFT JOIN categories c ON p.category_id = c.id
        WHERE p.id = #{id} AND p.status = 1
    """)
    Product findById(Long id);

    // 商品图片列表
    @Select("SELECT image_url FROM product_images WHERE product_id = #{productId} ORDER BY sort_order")
    List<String> findImages(Long productId);

    // ===== 卖家管理商品 =====

    @Insert("INSERT INTO products (shop_id, category_id, title, subtitle, price, original_price, " +
            "stock, main_image, detail) VALUES (#{shopId}, #{categoryId}, #{title}, #{subtitle}, " +
            "#{price}, #{originalPrice}, #{stock}, #{mainImage}, #{detail})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Product product);

    @Update("UPDATE products SET title=#{title}, subtitle=#{subtitle}, price=#{price}, " +
            "original_price=#{originalPrice}, stock=#{stock}, main_image=#{mainImage}, " +
            "detail=#{detail}, status=#{status} WHERE id=#{id} AND shop_id=#{shopId}")
    int update(Product product);

    @Update("UPDATE products SET status=#{status} WHERE id=#{id} AND shop_id=#{shopId}")
    int updateStatus(@Param("id") Long id, @Param("shopId") Long shopId, @Param("status") Integer status);

    // 扣库存（下订单时用）
    @Update("UPDATE products SET stock = stock - #{quantity}, sales = sales + #{quantity} " +
            "WHERE id = #{id} AND stock >= #{quantity}")
    int deductStock(@Param("id") Long id, @Param("quantity") Integer quantity);

    // 回滚库存（取消订单时用）
    @Update("UPDATE products SET stock = stock + #{quantity}, sales = sales - #{quantity} " +
            "WHERE id = #{id}")
    int restoreStock(@Param("id") Long id, @Param("quantity") Integer quantity);
}
