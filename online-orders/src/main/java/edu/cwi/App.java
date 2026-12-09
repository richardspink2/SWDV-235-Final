package edu.cwi;

import io.javalin.Javalin;
import io.javalin.http.staticfiles.Location;
import io.javalin.rendering.template.JavalinJte;

public class App {

  public static void main(String[] args) {

    UsersController usersController = new UsersController();
    Javalin.create(
            config -> {
              config.staticFiles.add("/public", Location.CLASSPATH);
              config.fileRenderer(new JavalinJte());
              config.routes.post("/register", usersController::create);
              config.routes.post("/login", usersController::authenticateUser);
            })
        .start(7070);
  }
}
