package edu.cwi;

import static io.javalin.apibuilder.ApiBuilder.*;

import io.javalin.Javalin;
import io.javalin.http.UnauthorizedResponse;
import io.javalin.http.staticfiles.Location;
import io.javalin.rendering.template.JavalinJte;
import java.util.List;

public class App {

  public static void main(String[] args) {

    UsersController usersController = new UsersController();
    OrdersController ordersController = new OrdersController();
    Javalin.create(
            config -> {
              config.staticFiles.add("/public", Location.CLASSPATH);
              config.fileRenderer(new JavalinJte());
              config.routes.beforeMatched(ctx -> {
                if (ctx.routeRoles().isEmpty()) {
                  return;
                }

                String role = ctx.cookieStore().get("user-role");

                if (role == null) {
                  throw new UnauthorizedResponse();
                }

                AppRole appRole = AppRole.valueOf(role);

                if (!ctx.routeRoles().contains(appRole)) {
                  throw new UnauthorizedResponse();
                }
              });
              config.routes.post("/register", usersController::create);
              config.routes.post("/login", usersController::authenticateUser);
              config.routes.apiBuilder(() -> {
                path(
                    "/orders",
                    List.of(AppRole.CUSTOMER, AppRole.ADMIN),
                    () -> {
                      get(ordersController::showOrders);
                      post(ordersController::create);
                      get("/{id}", ordersController::showOrder);
                    });
                path(
                    "/order/items",
                    List.of(AppRole.CUSTOMER, AppRole.ADMIN),
                    () -> {
                      post(ordersController::createItem);
                      delete("/{id}", ordersController::deleteItem);
                    });
              });
            })
        .start(7070);
  }
}
