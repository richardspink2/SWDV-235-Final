package edu.cwi;

import io.javalin.Javalin;
import io.javalin.http.UnauthorizedResponse;
import io.javalin.http.staticfiles.Location;
import io.javalin.rendering.template.JavalinJte;

public class App {

  public static void main(String[] args) {

    UsersController usersController = new UsersController();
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
            })
        .start(7070);
  }
}
