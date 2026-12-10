package edu.cwi.data;

import java.util.List;
import org.apache.ibatis.annotations.*;

public interface OrderMapper {

  @Select(
      "SELECT order_id as id, user_id, order_date, total_amount FROM orders WHERE user_id ="
          + " #{userId} ORDER BY order_id")
  List<Order> getAllByUserId(int userId);

  @Select(
      "SELECT order_id as id, user_id, order_date, total_amount FROM orders WHERE order_id ="
          + " #{orderId}")
  Order getById(int orderId);

  @Insert("INSERT INTO orders (user_id, total_amount) VALUES (#{userId}, #{totalAmount})")
  @Options(useGeneratedKeys = true, keyProperty = "id")
  int insert(Order order);

  @Update("UPDATE orders SET total_amount = #{totalAmount} WHERE order_id = #{id}")
  int updateTotal(Order order);
}
