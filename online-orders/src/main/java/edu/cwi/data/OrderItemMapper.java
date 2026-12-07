package edu.cwi.data;

import java.util.List;
import org.apache.ibatis.annotations.*;

public interface OrderItemMapper {

  @Select(
      "SELECT order_item_id as id, order_id, item_name, item_description, item_price, quantity,"
          + " total, created_at FROM order_items WHERE order_id = #{orderId} ORDER BY"
          + " order_item_id")
  List<OrderItem> getByOrderId(int orderId);

  @Select(
      "SELECT order_item_id as id, order_id, item_name, item_description, item_price, quantity,"
          + " total, created_at FROM order_items WHERE order_item_id = #{orderItemId}")
  OrderItem getById(int orderItemId);

  @Insert(
      "INSERT INTO order_items (order_id, item_name, item_description, item_price, quantity, total)"
          + " VALUES (#{orderId}, #{itemName}, #{itemDescription}, #{itemPrice}, #{quantity},"
          + " #{total})")
  @Options(useGeneratedKeys = true, keyProperty = "id")
  int insert(OrderItem item);

  @Delete("DELETE FROM order_items WHERE order_item_id = #{orderItemId}")
  int delete(int orderItemId);
}
