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

  public void createItem(Context ctx) {
    int userId = getUserId(ctx);
    OrderItem item = readOrderItem(ctx);

    if (item == null) {
      return;
    }

    try (SqlSession session = MyBatisConfiguration.getSqlSessionFactory().openSession()) {
      getOwnedOrder(session, item.getOrderId(), userId);

      OrderItemMapper itemMapper = session.getMapper(OrderItemMapper.class);
      itemMapper.insert(item);
      saveOrderTotal(session, item.getOrderId());
      session.commit();

      ctx.redirect("/orders/" + item.getOrderId());
    }
  }

  public void deleteItem(Context ctx) {
    int userId = getUserId(ctx);
    int itemId;

    try {
      itemId = Integer.parseInt(ctx.pathParam("id"));
    } catch (NumberFormatException ex) {
      throw new NotFoundResponse("Item not found");
    }

    try (SqlSession session = MyBatisConfiguration.getSqlSessionFactory().openSession()) {
      OrderItemMapper itemMapper = session.getMapper(OrderItemMapper.class);
      OrderItem item = itemMapper.getById(itemId);

      if (item == null) {
        throw new NotFoundResponse("Item not found");
      }

      getOwnedOrder(session, item.getOrderId(), userId);

      itemMapper.delete(itemId);
      saveOrderTotal(session, item.getOrderId());
      session.commit();

      ctx.status(204);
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

  private OrderItem readOrderItem(Context ctx) {
    String name = ctx.formParam("itemName");
    String priceText = ctx.formParam("itemPrice");

    if (name == null || name.isBlank() || priceText == null) {
      ctx.status(400).result("Enter an item name and price.");
      return null;
    }

    OrderItem item = new OrderItem();

    try {
      item.setOrderId(Integer.parseInt(ctx.formParam("orderId")));
      item.setItemPrice(new BigDecimal(priceText));
      item.setQuantity(Integer.parseInt(ctx.formParam("quantity")));
    } catch (IllegalArgumentException ex) {
      ctx.status(400).result("Enter a valid order, price, and whole-number quantity.");
      return null;
    }

    if (item.getItemPrice().compareTo(BigDecimal.ZERO) <= 0
        || item.getItemPrice().scale() > 2
        || item.getQuantity() <= 0) {
      ctx.status(400)
          .result("Use a positive price with at most two decimal places and a positive quantity.");
      return null;
    }

    item.setItemName(name.trim());
    item.setItemDescription(ctx.formParam("itemDescription"));
    item.setTotal(item.getItemPrice().multiply(BigDecimal.valueOf(item.getQuantity())));

    return item;
  }

  private BigDecimal orderTotal(List<OrderItem> items) {
    BigDecimal total = BigDecimal.ZERO;

    for (OrderItem item : items) {
      total = total.add(item.getTotal());
    }

    return total;
  }

  private void saveOrderTotal(SqlSession session, int orderId) {
    OrderItemMapper itemMapper = session.getMapper(OrderItemMapper.class);
    BigDecimal total = orderTotal(itemMapper.getByOrderId(orderId));

    Order order = new Order();
    order.setId(orderId);
    order.setTotalAmount(total);

    OrderMapper orderMapper = session.getMapper(OrderMapper.class);
    orderMapper.updateTotal(order);
  }
}
