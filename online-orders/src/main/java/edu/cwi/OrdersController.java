package edu.cwi;

import edu.cwi.data.Order;
import edu.cwi.data.OrderMapper;
import io.javalin.http.Context;
import io.javalin.http.NotFoundResponse;
import io.javalin.http.UnauthorizedResponse;
import org.apache.ibatis.session.SqlSession;

public class OrdersController {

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
