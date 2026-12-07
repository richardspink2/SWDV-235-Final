package edu.cwi;

import io.javalin.Javalin;
import io.javalin.http.staticfiles.Location;
import io.javalin.rendering.template.JavalinJte;

public class App {

  public static void main(String[] args) {

    Javalin.create(
            config -> {
              config.staticFiles.add("/public", Location.CLASSPATH);
              config.fileRenderer(new JavalinJte());
            })
        .start(7070);
  }
}
