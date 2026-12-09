package edu.cwi;

import edu.cwi.data.MyBatisConfiguration;
import edu.cwi.data.Order;
import edu.cwi.data.OrderItem;
import edu.cwi.data.OrderItemMapper;
import edu.cwi.data.OrderMapper;
import io.javalin.http.Context;
import io.javalin.http.NotFoundResponse;
import io.javalin.http.UnauthorizedResponse;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.session.SqlSession;

public class OrdersController {
  public void showOrders(Context ctx) {

    int userId = getUserId(ctx);

    try (SqlSession session = MyBatisConfiguration.getSqlSessionFactory().openSession()) {
      OrderMapper orderMapper = session.getMapper(OrderMapper.class);
      List<Order> orders = orderMapper.getAllByUserId(userId);

      ctx.render("jte/ordersPage.jte", Map.of("orders", orders));
    }
  }

  public void create(Context ctx) {
    int userId = getUserId(ctx);

    try (SqlSession session = MyBatisConfiguration.getSqlSessionFactory().openSession()) {
      OrderMapper orderMapper = session.getMapper(OrderMapper.class);

      Order order = new Order();
      order.setUserId(userId);
      order.setTotalAmount(BigDecimal.ZERO);

      orderMapper.insert(order);
      session.commit();

      ctx.redirect("/orders");
    }
  }

  public void showOrder(Context ctx) {
    int userId = getUserId(ctx);
    int orderId;

    try {
      orderId = Integer.parseInt(ctx.pathParam("id"));
    } catch (NumberFormatException ex) {
      throw new NotFoundResponse("Order not found");
    }

    try (SqlSession session = MyBatisConfiguration.getSqlSessionFactory().openSession()) {
      Order order = getOwnedOrder(session, orderId, userId);

      OrderItemMapper itemMapper = session.getMapper(OrderItemMapper.class);
      List<OrderItem> items = itemMapper.getByOrderId(orderId);

      ctx.render("jte/orderPage.jte", Map.of("order", order, "items", items));
    }
  }

  private int getUserId(Context ctx) {
    Object userId = ctx.cookieStore().get("user-id");

    if (!(userId instanceof Integer)) {
      throw new UnauthorizedResponse();
    }

    return (Integer) userId;
  }

  private Order getOwnedOrder(SqlSession session, int orderId, int userId) {
    OrderMapper orderMapper = session.getMapper(OrderMapper.class);
    Order order = orderMapper.getById(orderId);

    if (order == null || order.getUserId() != userId) {
      throw new NotFoundResponse("Order not found");
    }

    return order;
  }
}
